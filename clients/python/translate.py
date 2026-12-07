#!/usr/bin/env python3
"""CLI client for the Darija Translator REST service."""

from __future__ import annotations

import argparse
import os
import sys

import requests


def translate(text: str, api_url: str, username: str, password: str) -> str:
    response = requests.get(
        api_url,
        params={"text": text},
        headers={"Username": username, "Password": password},
        timeout=45,
    )
    try:
        payload = response.json()
    except ValueError as exc:
        raise RuntimeError(f"Non-JSON response ({response.status_code}): {response.text}") from exc

    if response.status_code >= 400:
        raise RuntimeError(payload.get("error") or f"HTTP {response.status_code}")
    return payload.get("translation") or str(payload)


def main() -> None:
    parser = argparse.ArgumentParser(description="Translate English text to Moroccan Darija.")
    parser.add_argument("text", nargs="?", help="Text to translate. Reads stdin if omitted.")
    parser.add_argument(
        "--url",
        default=os.environ.get(
            "TRANSLATOR_API_URL",
            "http://localhost:8080/darija-translator/api/translator",
        ),
    )
    parser.add_argument("--user", default=os.environ.get("TRANSLATOR_USER", "admin"))
    parser.add_argument("--password", default=os.environ.get("TRANSLATOR_PASSWORD", "admin123"))
    args = parser.parse_args()

    text = args.text if args.text is not None else sys.stdin.read()
    text = text.strip()
    if not text:
        raise SystemExit("Provide text as an argument or via stdin.")

    try:
        print(translate(text, args.url, args.user, args.password))
    except RuntimeError as exc:
        raise SystemExit(str(exc)) from exc


if __name__ == "__main__":
    main()
