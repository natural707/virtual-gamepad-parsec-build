# Virtual Gamepad para Parsec

App Android que transforma o celular em um **controle estilo Xbox** para jogar no
PC com os amigos via Parsec.

```
 Celular (app)  --UDP 60Hz-->  PC (receiver.py)  -->  Controle Xbox 360 virtual
                                                          |
                                                    jogo / Parsec
```

## Como funciona (importante)

Um app Android comum **não consegue** injetar um controle dentro de outro app
(como o cliente Parsec) sem root. Por isso a arquitetura usada aqui é a que
funciona de verdade:

1. O app envia o estado do controle pela rede local (UDP, ~60 Hz).
2. No PC, o `pc_receiver/receiver.py` recebe os pacotes e cria um **controle
   Xbox 360 virtual** usando o driver ViGEmBus.
3. O jogo no PC vê um controle real. Seus amigos assistem pela tela do Parsec.

Isso cobre o caso clássico: o jogo roda no PC e cada amigo usa o próprio celular
como controle.

## Estrutura

```
app/                     aplicativo Android (Kotlin + Jetpack Compose)
pc_receiver/receiver.py  receptor UDP para Windows (vgamepad + ViGEmBus)
.github/workflows/       build automático do APK no GitHub Actions
```

## Baixar o APK

O APK é compilado automaticamente pelo GitHub Actions a cada push.

- Link direto da última versão:
  `https://github.com/natural707/virtual-gamepad-parsec-build/releases/latest/download/app-debug.apk`
- Ou em **Actions → Build APK → artifacts**.

## Usar no PC

```powershell
# 1. Instale o driver ViGEmBus (uma vez)
#    https://github.com/nefarius/ViGEmBus/releases

# 2. Instale a dependência Python
pip install vgamepad

# 3. Rode o receptor
python pc_receiver/receiver.py
```

No celular: abra o app, toque no **⚙** e informe o IP do PC (ex.: `192.168.0.10`)
e a porta `4567`. Os dois precisam estar no mesmo Wi-Fi.

## Controles

| Elemento | Função |
| --- | --- |
| Stick esquerdo | Movimento |
| Stick direito | Câmera |
| A / B / X / Y | Botões |
| LB / RB | Bumpers |
| LT / RT | Gatilhos (digitais) |
| D-Pad | Direcional |
| BACK / START / GUIDE | Sistema |
| L3 / R3 | Clique dos sticks |
| ⚙ | Configurar IP/porta |

## Compilar localmente

```powershell
.\gradlew.bat assembleDebug
# APK em app\build\outputs\apk\debug\app-debug.apk
```

Requisitos: JDK 17 e Android SDK 34 (`ANDROID_HOME` configurado), ou apenas abrir
a pasta no Android Studio.

## Protocolo UDP

```
G|seq|LX|LY|RX|RY|LT|RT|mask\n
```

- `LX/LY/RX/RY`: -1..1 (Y positivo = para cima)
- `LT/RT`: 0..1
- `mask`: bitmask dos botões (ordem em `GamepadState.kt` / `receiver.py`)
