-- Migration V2 : données initiales pour tester
INSERT INTO tasks (id, title, description, status, priority, created_at, updated_at) VALUES
  ('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'Dockeriser l''application',    'Créer Dockerfile multi-stage pour le backend et le frontend', 'TODO',        'HIGH',   NOW(), NOW()),
  ('b2c3d4e5-f6a7-8901-bcde-f12345678901', 'Configurer le pipeline CI/CD', 'GitHub Actions : build, test, push image Docker',             'IN_PROGRESS', 'HIGH',   NOW(), NOW()),
  ('c3d4e5f6-a7b8-9012-cdef-123456789012', 'Déployer sur Kubernetes',      'Créer les manifests k8s : Deployment, Service, Ingress',       'TODO',        'MEDIUM', NOW(), NOW()),
  ('d4e5f6a7-b8c9-0123-defa-234567890123', 'Configurer Prometheus/Grafana','Installer le stack de monitoring sur le cluster',             'TODO',        'MEDIUM', NOW(), NOW()),
  ('e5f6a7b8-c9d0-1234-efab-345678901234', 'Lire la doc Linux Phase 0',    'Maîtriser les commandes de base pour le DevOps',               'DONE',        'LOW',    NOW(), NOW());
