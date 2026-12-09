package com.brendler.gpsfake;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Atualização do app pelo GitHub Releases (gratuito, sem servidor próprio).
 *
 * 1. Consulta a última Release do repositório.
 * 2. Se a versão for maior que a instalada, baixa o APK anexado.
 * 3. Entrega o APK ao instalador do Android (PackageInstaller).
 *
 * O Android só aceita a atualização se o APK for assinado com a MESMA chave do app
 * instalado, então ninguém consegue empurrar um APK falso por esse caminho.
 */
public final class UpdateManager {

    public static final String REPO = "fbrendler/brendler-gps-fake";
    private static final String LATEST_URL =
            "https://api.github.com/repos/" + REPO + "/releases/latest";
    private static final String DOWNLOAD_PREFIX = "https://github.com/" + REPO + "/releases/download/";

    static final String ACTION_RESULT = "com.brendler.gpsfake.UPDATE_RESULT";

    private UpdateManager() { }

    public static class Release {
        public String version;
        public String notes;
        public String apkUrl;
        public long size;
    }

    public interface Progress {
        void onProgress(int percent);
    }

    public static String currentVersion(Context c) {
        try {
            String v = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
            return v == null ? "0" : v;
        } catch (Exception e) {
            return "0";
        }
    }

    /** Última Release com APK anexado, ou null se não houver nenhuma. */
    public static Release fetchLatest() throws Exception {
        HttpURLConnection c = open(LATEST_URL);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        try {
            int code = c.getResponseCode();
            if (code == 404) return null; // ainda não existe Release
            if (code != 200) throw new Exception("HTTP " + code);
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();

            JSONObject o = new JSONObject(sb.toString());
            JSONArray assets = o.optJSONArray("assets");
            if (assets == null) return null;
            for (int i = 0; i < assets.length(); i++) {
                JSONObject a = assets.getJSONObject(i);
                String name = a.optString("name", "");
                String url = a.optString("browser_download_url", "");
                // só aceita APK que veio da Release do nosso repositório
                if (name.toLowerCase().endsWith(".apk") && url.startsWith(DOWNLOAD_PREFIX)) {
                    Release r = new Release();
                    r.version = o.optString("tag_name", "");
                    r.notes = o.optString("body", "");
                    r.apkUrl = url;
                    r.size = a.optLong("size", 0);
                    return r;
                }
            }
            return null;
        } finally {
            c.disconnect();
        }
    }

    /** Baixa o APK e entrega ao instalador. Chamar fora da thread principal. */
    public static void downloadAndInstall(Context ctx, Release r, Progress progress) throws Exception {
        if (r.apkUrl == null || !r.apkUrl.startsWith(DOWNLOAD_PREFIX)) {
            throw new Exception("Endereço do APK não confiável.");
        }
        PackageInstaller installer = ctx.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params =
                new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(ctx.getPackageName());
        if (Build.VERSION.SDK_INT >= 31) {
            // Android 12+: atualiza sem pedir confirmação quando o próprio app é o instalador
            params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
        }

        int id = installer.createSession(params);
        PackageInstaller.Session session = installer.openSession(id);
        try {
            HttpURLConnection c = open(r.apkUrl);
            try {
                if (c.getResponseCode() != 200) throw new Exception("HTTP " + c.getResponseCode());
                long total = c.getContentLength();
                if (total <= 0) total = r.size;

                InputStream in = c.getInputStream();
                OutputStream out = session.openWrite("update.apk", 0, total > 0 ? total : -1);
                byte[] buf = new byte[64 * 1024];
                long done = 0;
                int n, last = -1;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    done += n;
                    if (total > 0 && progress != null) {
                        int pc = (int) Math.min(100, done * 100 / total);
                        if (pc != last) {
                            last = pc;
                            progress.onProgress(pc);
                        }
                    }
                }
                if (total > 0 && done != total) throw new Exception("Download incompleto.");
                session.fsync(out);
                out.close();
                in.close();
            } finally {
                c.disconnect();
            }

            Intent intent = new Intent(ctx, InstallResultReceiver.class)
                    .setAction(ACTION_RESULT)
                    .setPackage(ctx.getPackageName());
            int flags = PendingIntent.FLAG_UPDATE_CURRENT
                    | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
            PendingIntent pending = PendingIntent.getBroadcast(ctx, id, intent, flags);
            session.commit(pending.getIntentSender());
        } catch (Exception e) {
            session.abandon();
            throw e;
        } finally {
            session.close();
        }
    }

    private static HttpURLConnection open(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(30000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", GeoSearch.USER_AGENT);
        return c;
    }
}
