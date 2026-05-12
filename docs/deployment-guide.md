# Deployment Guide

## Build Images

```bash
docker build --build-arg SERVICE=task-service -t task-platform/task-service:0.1.0 .
docker build --build-arg SERVICE=worker-service -t task-platform/worker-service:0.1.0 .
```

## Apply Kubernetes Manifests

```bash
kubectl apply -f deploy/k8s/namespace.yaml
kubectl apply -f deploy/k8s/config.yaml
kubectl apply -f deploy/k8s/secrets.yaml
kubectl apply -f deploy/k8s/services.yaml
kubectl apply -f deploy/k8s/deployments.yaml
kubectl apply -f deploy/k8s/hpa.yaml
kubectl apply -f deploy/k8s/ingress.yaml
```

## Operational Checks

- Verify `/healthz` and `/readyz` for every service.
- Watch Kafka consumer lag before increasing worker replicas.
- Confirm PostgreSQL partition count matches expected task volume.
- Alert on retry queue depth, failed jobs, worker heartbeat gaps, and enqueue latency.
