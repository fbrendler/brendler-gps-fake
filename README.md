<p align="center">
  <img src="docs/logo.png" width="140" alt="FAKE GPS by Brendler">
</p>

<h1 align="center">FAKE GPS by Brendler</h1>

<p align="center">
  App Android simples para simular a localização GPS.<br>
  Mapa OpenStreetMap • busca por endereço, nome ou CEP • favoritos • funciona com Google Maps • atualiza sozinho
</p>

<p align="center">
  <img src="docs/screenshots/1_inicio.png" width="200">
  <img src="docs/screenshots/2_ativo.png" width="200">
  <img src="docs/screenshots/3_busca.png" width="200">
  <img src="docs/screenshots/4_favoritos.png" width="200">
</p>

## Download

Baixe o APK na página de [Releases](../../releases/latest).

Requer Android 6.0 ou mais novo.

## Recursos

- **Ponto fixo:** toque no mapa ou arraste o pino.
- **Busca:** aceita endereço, nome de lugar, CEP (`01310-100`) ou coordenadas (`-23.56, -46.65`).
- **Favoritos:** salve locais e use-os com um toque.
- **Funciona com Google Maps, WhatsApp e outros apps:** simula o GPS do Android e também o Google Play Services. Não é preciso desligar o Wi‑Fi nem a "Precisão de local do Google".
- **Atualização automática:** ao abrir, o app confere se há uma versão nova aqui no GitHub e instala sozinho.
- **Notificação com botão Parar.** A localização continua sendo enviada mesmo com a tela desligada.
- **Gratuito e sem anúncios.** Usa só serviços abertos: OpenStreetMap, Nominatim, ViaCEP e GitHub.

## Como usar

1. Instale o APK. Se o Android pedir, permita "Instalar apps desconhecidos".
2. Ative as **Opções do desenvolvedor**: Configurações › Sobre o telefone › toque 7 vezes em **Número da versão**.
3. Em **Opções do desenvolvedor**, toque em **Selecionar app de local fictício** e escolha **FAKE GPS by Brendler**.
4. Abra o app, escolha o local e toque em **Iniciar GPS Fake**.

O topo do app mostra a situação:
- **● Ativo:** a simulação está completa.
- **● Ativo (só GPS):** o Google Play Services não aceitou a simulação. Toque nesse texto para ver o motivo.

> Use com responsabilidade: para testes de apps, demonstrações e privacidade. Alguns apps e jogos proíbem localização simulada nos termos de uso.

## Atualização automática

Ao abrir, o app consulta a última [Release](../../releases/latest). Se a versão for maior que a instalada, ele baixa o APK e instala.

- Na **primeira** atualização, o Android pede duas coisas: liberar "Instalar apps desconhecidos" para o app e tocar em **Atualizar**.
- Nas seguintes, no **Android 12 ou mais novo**, a atualização costuma ser silenciosa. Em versões mais antigas o Android sempre pede o toque em **Atualizar**.
- Com o GPS Fake ligado, o app **não** atualiza (para não interromper a simulação). Ele confere de novo na próxima abertura.
- Para conferir na hora, toque em **"Verificar atualização"**, no rodapé do app.
- O Android só aceita o APK se ele for assinado com a **mesma chave** do app instalado, então ninguém consegue empurrar um APK falso por esse caminho.

### Publicar uma versão nova (para quem mantém o projeto)

1. Aumente `versionCode` e `versionName` (em `build.sh` e `app/build.gradle`).
2. Gere o APK, assinado com a **mesma chave** de sempre.
3. Crie uma Release no GitHub com a tag igual à versão (por exemplo `v1.7`) e anexe o APK.

Pronto: quem tem o app instalado recebe a atualização na próxima abertura.

## Compilar

### Android Studio

Abra a pasta do projeto. O Gradle baixa o `play-services-location` automaticamente.

### Linux, sem Gradle

O script `build.sh` monta o APK com aapt2, javac, dx e apksigner. Ele foi usado para gerar o APK da Release.

Antes de rodar, coloque em `third_party/jars/` os `.jar`, e em `third_party/res/` os recursos, destas bibliotecas:

- `play-services-location`
- `play-services-base`
- `play-services-basement`
- `play-services-tasks`
- `androidx.collection`

Elas não estão no repositório porque são bibliotecas do Google.

## Estrutura

```
app/src/main/
├── java/com/brendler/gpsfake/
│   ├── MainActivity.java           # tela, mapa, busca e favoritos
│   ├── MockLocationService.java    # serviço que envia a localização falsa
│   ├── GeoSearch.java              # busca por nome (Nominatim), CEP (ViaCEP) e coordenadas
│   ├── UpdateManager.java          # atualização automática pelo GitHub Releases
│   ├── InstallResultReceiver.java  # resultado da instalação da atualização
│   └── VersionCompare.java         # compara versões (v1.6 < v1.10)
├── assets/map.html                 # mapa Leaflet + OpenStreetMap
└── res/                            # layout, ícones e cores
```

---

Brendler© — contato: fabiobrendler@outlook.com
