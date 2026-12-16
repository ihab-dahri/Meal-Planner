# MealPlanner


Auteur: Ihab Dahri

Un service REST pour gérer des recettes et préparer le menu de la semaine.
On peut chercher et filtrer les recettes, voir les quantités pour un nombre de
personnes donné, noter une recette ou la mettre en favori, puis remplir le menu
(midi et soir, du lundi au dimanche).

Le projet est en deux parties. Côté serveur, une API Jakarta REST sous /api qui renvoie
du JSON (et du XML pour le détail d'une recette). Les données sont gardées en mémoire et
chargées au démarrage depuis recipes.json. Côté client, des pages HTML qui appellent
l'API en JavaScript avec fetch. Une recette qui est dans le menu ne peut pas être
supprimée, le serveur répond 409.

Pour lancer le projet (Java 17, Maven, GlassFish 7) :

    mvn clean package
    asadmin deploy --force=true target/mealplanner.war

Puis aller sur http://localhost:8080/mealplanner/
L'API se teste aussi avec curl, par exemple :

    curl http://localhost:8080/mealplanner/api/recipes?tag=vegetarian
