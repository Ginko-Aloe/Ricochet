# Ricochet

Rappels de tâches récurrentes. Deux façons de revenir : repartir de ce qui a été
fait, ou suivre un calendrier.

## Langage

### Tâches et rythmes

**Tâche** :
Une chose à refaire régulièrement, avec son nom, son rythme et son historique.
_Éviter_ : rappel, habitude

**Rythme** :
La façon dont une tâche revient : Ricochet ou Rendez-vous.
_Éviter_ : récurrence, fréquence

**Ricochet** :
Rythme dont l'échéance repart du dernier accomplissement, une période plus loin.
_Éviter_ : date glissante, intervalle

**Période** :
L'écart entre un accomplissement et l'échéance suivante d'un Ricochet, en heures,
jours, semaines ou mois. Un mois est un mois du calendrier : fait le 31 janvier, dû
le dernier jour de février.
_Éviter_ : intervalle, durée

**Rendez-vous** :
Rythme qui suit un calendrier (jours de la semaine, du mois, rang dans le mois, date
annuelle) à une heure donnée, que la tâche ait été faite ou non.
_Éviter_ : date fixe, événement

**Occurrence** :
Une date-heure où tombe un Rendez-vous. Le jour s'entend comme une journée : « lundi
à 1 h », avec un changement de jour à 3 h, tombe la nuit de lundi à mardi.

### Accomplir

**Accomplissement** :
Le fait d'avoir fait une tâche, à un instant donné ; l'historique en est la liste.
À l'écran : « Fait ».
_Éviter_ : complétion, validation

**Échéance** :
L'instant où une tâche est due.
_Éviter_ : deadline, date limite

**Oubli** :
Une occurrence de Rendez-vous passée sans accomplissement. Absorbée par défaut ; à
rattraper si la tâche tient le compte des oublis.
_Éviter_ : occasion manquée, dette

### Bouger une échéance

**Décalage** :
Un déplacement de la prochaine échéance d'une tâche, plus tôt ou plus tard, sans
toucher à l'historique. Il compte depuis l'échéance, ou depuis maintenant si elle
est passée, et vaut jusqu'à ce que le rythme donne une autre échéance : le prochain
accomplissement, ou un rythme modifié ; retirer cet accomplissement le rétablit. Il
se dit par la nouvelle date, pas par un nombre de jours. Pour un Rendez-vous, il ne
vaut que pour la prochaine occurrence, qu'il remplace — un accomplissement s'y
mesure —, et reste entre l'occurrence précédente et la suivante.
_Éviter_ : replanification, report

**Saut** :
Une occurrence de Rendez-vous écartée volontairement : elle n'est pas due et ne
compte pas comme oubli, la suivante devient l'échéance. Elle vise toujours la
prochaine échéance, fût-ce un oubli déjà passé, qu'elle solde sans accomplissement.
Elle figure dans l'historique, à sa date, et ne peut qu'en être retirée. N'existe pas
pour un Ricochet, qui ignore ceux hérités d'un Rendez-vous converti.
_Éviter_ : annulation, dispense

Un Décalage ou un Saut qui vise un oubli **absorbé** pardonne les oublis d'avant,
comme le ferait un accomplissement.

**Report** :
Le rappel redonné plus tard depuis la notification (« Dans 1 heure ») ; l'échéance
ne bouge pas, la tâche reste en retard.
_Éviter_ : snooze, décalage

### Journée

**Changement de jour** :
L'heure à laquelle une journée commence, minuit par défaut. À 3 h, ce qui se passe
avant 3 h appartient à la veille.
_Éviter_ : début de journée, fin de journée

**Journée** :
La période entre deux changements de jour. C'est elle que comptent « Demain »,
« Dans N jours », le calendrier et le rappel du matin ; les dates affichées dans
l'historique restent celles de l'horloge.
_Éviter_ : jour calendaire
