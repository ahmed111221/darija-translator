# Lancer les services

WildFly (API) doit tourner **avant** les clients.

## JEE / WildFly

```bash
cd rest-service
./mvnw wildfly:run
```

## PHP
```bash
php -S localhost:8000 -t clients/php
```

## Python

```bash
pip install -r requirements.txt
python gui.py
```
