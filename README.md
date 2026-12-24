# Kubernetes for Spring Boot 4

Companion code for the book *Kubernetes for Spring Boot 4* by Aneesh Kumar.

Spring Boot 4.2.1, Java 25, Spring Cloud Kubernetes 5.1.1. Applied to a three-node kind cluster with Kubernetes 1.37.

## What you need

Java 25, Maven 3.9, Docker, kubectl, kind and Helm 4.

## Quick start

```bash
mvn verify                      # builds the jars; the tests need Docker
./scripts/up.sh                 # cluster, images, database, migration, services
kubectl apply -f k8s/lab/toolbox.yaml
kubectl -n shopkube wait pod/toolbox --for=condition=Ready
kubectl -n shopkube exec toolbox -- curl -s http://catalog/api/source
```

If the k3s test does not start on a host with cgroup v1, skip it with
`mvn verify -Dtest='!ManifestsOnK3sTests' -Dsurefire.failIfNoSpecifiedTests=false`,
or see Chapter 23 for the k3s argument it needs.

Remove everything with `kind delete cluster --name shopkube`.

## Modules

| Module | What it is | Chapters |
|---|---|---|
| `shopkube-catalog` | Read-only product service, configured from files | 3, 7, 10 |
| `shopkube-orders` | Orders with JPA, Flyway, PostgreSQL and retries | 3, 9, 13, 16, 17 |
| `shopkube-report` | A command line application for a CronJob | 14 |
| `shopkube-lab` | Misbehaves on request: slow, leaking, broken | 5, 8, 9, 15, 24 |
| `shopkube-ops` | Spring Cloud Kubernetes: discovery, reload, leader election | 11 |
| `manifest-tests` | Rules for the manifests, and a check against a k3s API server | 23 |

## Folders

| Folder | Content | Chapters |
|---|---|---|
| `Dockerfile`, `Dockerfile.aot` | Layered image, and one with an AOT cache | 4, 5 |
| `k8s/` | Plain manifests, numbered in the order to apply | 7 to 17, 22 |
| `k8s/lab/` | Experiments and the toolbox pod | 2, 5, 8, 9, 21 |
| `helm/` | A chart for any Spring Boot web service, with two value files | 18 |
| `kustomize/` | A base with a dev and a prod overlay | 19 |
| `argocd/`, `.github/` | GitOps application and CI workflow | 20 |
| `infra/` | kind configuration, and an optional network policy engine | 2, 22 |
| `scripts/` | Cluster setup and the rollout experiment | 2, 9 |

The secrets in `k8s/` are demo values for a local cluster. Do not reuse them.

## Licence

MIT, see [LICENSE](LICENSE).
