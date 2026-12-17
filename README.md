Ihab Dahri

# MealPlanner

Application de gestion de recettes et de planification des repas de la semaine.

On peut rechercher et filtrer les recettes, afficher les quantités pour un nombre de
personnes donné, noter une recette ou la mettre en favori. On peut aussi composer le
menu de la semaine, midi et soir, à partir des recettes du catalogue.

L'application est séparée en deux parties : un service REST qui renvoie les données
en JSON, et un client web en HTML et JavaScript qui appelle ce service. Une recette
utilisée dans le menu ne peut pas être supprimée.
