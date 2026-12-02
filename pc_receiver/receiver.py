"""
Virtual Gamepad - receptor para PC
==================================

Recebe os pacotes UDP enviados pelo app Android e transforma em um controle
Xbox 360 virtual (via ViGEmBus), que qualquer jogo no PC reconhece.

Instalacao (Windows):
  1. Instale o driver ViGEmBus:
     https://github.com/nefarius/ViGEmBus/releases
  2. pip install vgamepad
  3. python receiver.py

Uso:
  python receiver.py            # porta padrao 4567
  python receiver.py 5000       # outra porta

No app Android, toque na engrenagem e informe o IP do PC + a porta.
"""

import socket
import sys

try:
    import vgamepad as vg
except ImportError:
    print("Dependencia ausente. Rode: pip install vgamepad")
    sys.exit(1)

PORT = int(sys.argv[1]) if len(sys.argv) > 1 else 4567

# Ordem dos bits definida em GamepadButton.kt
BUTTONS = [
    (0, vg.XUSB_BUTTON.XUSB_GAMEPAD_A),
    (1, vg.XUSB_BUTTON.XUSB_GAMEPAD_B),
    (2, vg.XUSB_BUTTON.XUSB_GAMEPAD_X),
    (3, vg.XUSB_BUTTON.XUSB_GAMEPAD_Y),
    (4, vg.XUSB_BUTTON.XUSB_GAMEPAD_LEFT_SHOULDER),
    (5, vg.XUSB_BUTTON.XUSB_GAMEPAD_RIGHT_SHOULDER),
    (6, vg.XUSB_BUTTON.XUSB_GAMEPAD_BACK),
    (7, vg.XUSB_BUTTON.XUSB_GAMEPAD_START),
    (8, vg.XUSB_BUTTON.XUSB_GAMEPAD_LEFT_THUMB),
    (9, vg.XUSB_BUTTON.XUSB_GAMEPAD_RIGHT_THUMB),
    (10, vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_UP),
    (11, vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_DOWN),
    (12, vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_LEFT),
    (13, vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_RIGHT),
    (14, vg.XUSB_BUTTON.XUSB_GAMEPAD_GUIDE),
]


def clamp(value: float) -> float:
    return max(-1.0, min(1.0, value))


def main() -> None:
    pad = vg.VX360Gamepad()

    sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    sock.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    sock.bind(("0.0.0.0", PORT))

    print(f"Controle virtual pronto. Ouvindo UDP na porta {PORT}...")
    print("Feche com Ctrl+C.")

    last_mask = -1
    while True:
        data, addr = sock.recvfrom(2048)
        try:
            text = data.decode("ascii").strip()
            parts = text.split("|")
            if len(parts) != 9 or parts[0] != "G":
                continue

            _, _seq, lx, ly, rx, ry, lt, rt, mask = parts
            lx, ly, rx, ry = (clamp(float(v)) for v in (lx, ly, rx, ry))
            lt, rt = (max(0.0, min(1.0, float(v))) for v in (lt, rt))
            mask = int(mask)

            pad.left_joystick_float(x_value_float=lx, y_value_float=ly)
            pad.right_joystick_float(x_value_float=rx, y_value_float=ry)
            pad.left_trigger_float(value_float=lt)
            pad.right_trigger_float(value_float=rt)

            if mask != last_mask:
                for bit, button in BUTTONS:
                    if mask & (1 << bit):
                        pad.press_button(button=button)
                    else:
                        pad.release_button(button=button)
                last_mask = mask

            pad.update()
        except Exception as exc:  # pacote corrompido nao derruba o receptor
            print(f"pacote ignorado ({addr}): {exc}")


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("\nEncerrado.")
