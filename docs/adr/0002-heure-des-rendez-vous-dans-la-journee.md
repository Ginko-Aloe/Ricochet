# L'heure d'un Rendez-vous se lit dans la journée, pas à l'horloge

Le changement de jour (minuit par défaut, réglable à la minute) découpe le temps en
journées : « Demain », « Dans N jours », le calendrier et le rappel du matin les
comptent. Un Rendez-vous « lundi à 1 h » avec un changement de jour à 3 h tombe donc
**la nuit de lundi à mardi**, à 1 h mardi à l'horloge : c'est ce qu'entend un
couche-tard, et c'est là que le calendrier, qui suit les journées, l'affiche.

## Option écartée

- **Lire l'heure à l'horloge** (lundi 1 h = lundi 1 h) : plus littéral et sans effet
  de bord, mais le calendrier afficherait ce rendez-vous dimanche.

## Conséquences

- Changer le réglage déplace d'un jour les occurrences dont l'heure tombe avant le
  nouveau changement de jour. C'est voulu ; l'écran de réglage doit le laisser
  deviner.
- Les dates écrites dans l'historique restent celles de l'horloge : un Fait à 1 h 30
  mardi s'affiche « mardi à 1:30 », même s'il compte pour la journée du lundi.
- Si le changement de jour tombe après le rappel du matin, celui-ci annonce la
  journée qui commence ensuite.
