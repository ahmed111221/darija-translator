#!/usr/bin/env python3
"""Desktop GUI for the Darija Translator REST service."""

from __future__ import annotations

import os
import threading
import tkinter as tk
from tkinter import messagebox

from translate import translate

API_URL = os.environ.get(
    "TRANSLATOR_API_URL",
    "http://localhost:8080/darija-translator/api/translator",
)
USERNAME = os.environ.get("TRANSLATOR_USER", "admin")
PASSWORD = os.environ.get("TRANSLATOR_PASSWORD", "admin123")

BG = "#16131a"
CARD = "#221c22"
GOLD = "#d4af37"
TEXT = "#f4efe8"
MUTED = "#c8bfb4"
ERROR = "#ffb4b0"


class DarijaApp(tk.Tk):
    def __init__(self) -> None:
        super().__init__()
        self.title("Darija Translator")
        self.geometry("560x520")
        self.minsize(480, 440)
        self.configure(bg=BG)

        title = tk.Label(self, text="Darija Translator", fg=GOLD, bg=BG, font=("Georgia", 22, "bold"))
        title.pack(pady=(24, 4))
        tk.Label(self, text="English → Moroccan Darija", fg=MUTED, bg=BG, font=("Helvetica", 12)).pack()

        self.source = tk.Text(self, height=7, wrap="word", bg=CARD, fg=TEXT, insertbackground=TEXT,
                              relief="flat", font=("Helvetica", 14), padx=12, pady=12)
        self.source.pack(fill="both", expand=True, padx=24, pady=(16, 8))
        self.source.insert("1.0", "Hello")

        self.button = tk.Button(
            self,
            text="Translate",
            command=self.on_translate,
            bg=GOLD,
            fg="#1b0e12",
            activebackground="#c5a028",
            relief="flat",
            font=("Helvetica", 14, "bold"),
            cursor="hand2",
            pady=8,
        )
        self.button.pack(fill="x", padx=24, pady=8)

        result_frame = tk.Frame(self, bg=CARD)
        result_frame.pack(fill="both", expand=True, padx=24, pady=(8, 24))
        tk.Label(result_frame, text="DARIJA", fg=GOLD, bg=CARD, font=("Helvetica", 10, "bold")).pack(anchor="w", padx=12, pady=(10, 0))
        self.result = tk.Label(result_frame, text="", fg=TEXT, bg=CARD, font=("Helvetica", 16),
                               wraplength=480, justify="left", anchor="nw")
        self.result.pack(fill="both", expand=True, padx=12, pady=10)

        self.status = tk.Label(self, text="WildFly must be running on localhost:8080", fg=MUTED, bg=BG, font=("Helvetica", 10))
        self.status.pack(pady=(0, 12))

        self.bind("<Command-Return>", lambda _e: self.on_translate())
        self.bind("<Control-Return>", lambda _e: self.on_translate())

    def on_translate(self) -> None:
        text = self.source.get("1.0", "end").strip()
        if not text:
            messagebox.showinfo("Darija Translator", "Enter some English text first.")
            return
        self.button.configure(state="disabled", text="Translating...")
        self.status.configure(text="Calling the REST API…", fg=MUTED)
        threading.Thread(target=self._call_api, args=(text,), daemon=True).start()

    def _call_api(self, text: str) -> None:
        try:
            translation = translate(text, API_URL, USERNAME, PASSWORD)
            self.after(0, lambda: self._show_ok(translation))
        except Exception as exc:  # noqa: BLE001
            message = str(exc)
            self.after(0, lambda: self._show_error(message))

    def _show_ok(self, translation: str) -> None:
        self.result.configure(text=translation, fg=TEXT)
        self.status.configure(text="Done", fg=GOLD)
        self.button.configure(state="normal", text="Translate")

    def _show_error(self, message: str) -> None:
        short = message if len(message) < 180 else "Translation failed. Is WildFly running?"
        self.result.configure(text=short, fg=ERROR)
        self.status.configure(text="Error", fg=ERROR)
        self.button.configure(state="normal", text="Translate")


def main() -> None:
    DarijaApp().mainloop()


if __name__ == "__main__":
    main()
