# Sentiment AI в Kubernetes

## Установка
```bash
minikube start --cpus=4 --memory=8g
or 
minikube start 
docker build -t sentiment-api .
minikube image load sentiment-api:latest
kubectl apply -f k8s/
```

## Тестирование
```bash
curl $(minikube service sentiment-api-service --url)/api/sentiment?text=This is great!
```