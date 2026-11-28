# La période d'un Ricochet peut être un mois du calendrier

Jusqu'à la 1.0, la période d'un Ricochet était une durée fixe (heures, jours,
semaines), stockée en secondes. On y ajoute le mois, entendu comme **mois du
calendrier** : fait le 12 mars, dû le 12 avril ; fait le 31 janvier, dû le dernier
jour de février, comme le « dernier jour » des Rendez-vous. La période cesse donc
d'être une durée : son échéance se calcule dans le fuseau du téléphone, et le
stockage, l'export CSV et le report doivent savoir la dire.

## Options écartées

- **30 jours** : une durée de plus, rien à changer au format, mais l'échéance dérive
  dans le mois (12 mars → 11 avril → 11 mai…), ce qui trahit l'intention « tous les
  mois ».
- **Années** : inutiles, « tous les 12 mois » suffit, et un rythme annuel à date
  fixe est déjà un Rendez-vous annuel.

## Conséquences

- Le CSV gagne, en fin de ligne, une colonne `periode` lisible en ISO-8601 (`PT8H`,
  `P3D`, `P1M`) ; `periode_heures` reste pour la compatibilité et reste vide pour un
  mois.
- Le report, proportionnel à la période, s'appuie sur une durée typique du mois.
- Dans le même changement de format, une tâche garde à part les **Sauts** de ses
  occurrences de Rendez-vous. Ils figurent dans l'historique et dans le CSV, dont une
  dernière colonne `evenement` vaut `fait` ou `saute` ; un Ricochet les ignore.
- Les fichiers écrits par la 1.0 se relisent tels quels : les champs nouveaux
  (`periodeMois`, `decalage`, `sauts`) n'y figurent que s'ils servent.
