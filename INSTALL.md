# Intégration — branche atelier3
Ce ZIP est un complément du dépôt original. Il remplace la version précédente du module candidature, si celle-ci a déjà été copiée localement. Ne pas conserver les anciennes classes com.awd.candidature.

```bash
git clone https://github.com/Hibabenamara/atelier-microservices.git
cd atelier-microservices
git switch atelier3
# Extraire le ZIP à la racine du dépôt.
# Si une ancienne version existe, supprimer uniquement son dossier src/main/java/com/awd/candidature et src/test/java/com/awd/candidature.
git add microservices/candidature INSTALL.md
git commit -m "Complete Atelier 3 - communication synchrone"
git push origin atelier3
```
Voir microservices/candidature/README.md pour démarrer et tester. Le gateway conserve son port d'origine dans le dépôt : le lancer sur 8080 si nécessaire. Aucun résultat de test ou capture n'est simulé.
