FROM python:3.13-slim
WORKDIR /app
ENV PYTHONUNBUFFERED=1
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY . .
EXPOSE 8099
# Crée les tables si besoin, puis lance le serveur
CMD ["sh", "-c", "python manage.py migrate --noinput && waitress-serve --port=8099 config.wsgi:application"]
