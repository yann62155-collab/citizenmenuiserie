# Citizen Menuiserie

Mod NeoForge **21.1.215** pour Minecraft **1.21.1** (Java 21), pour le serveur RP Citizen.
Il ajoute les portes à clé, les clés, l'établi de menuiserie et la machine à clés.

## Compilation

```
./gradlew build
```
Le JAR est créé dans `build/libs/citizenmenuiserie-1.0.1.jar`. Il faut l'installer **sur le serveur et chez les joueurs** (blocs, items et écrans personnalisés).

## Contenu

| Élément | Rôle |
|---|---|
| Établi de menuiserie | Seul moyen de fabriquer une porte à clé. Il donne **toujours** la porte et sa clé ensemble. |
| Machine à clés | Forge des clés vierges et duplique une clé existante. |
| Portes à clé | Chêne, épicéa, bouleau, chêne noir, fer forgé |
| Clés | Fer, cuivre, or (+ clés vierges dans chaque matière) |

### Recettes (établi classique)
- **Établi de menuiserie** : 3 lingots de fer / planche, établi, planche / 3 planches
- **Machine à clés** : 3 lingots de fer / fer, meule, fer / 3 pierres lisses

### Établi de menuiserie
1. Choisir le modèle de porte et le style de clé.
2. Facultatif : graver un nom de serrure (ex. « Boutique de Jean »).
3. **Fabriquer** : les matériaux sont pris dans l'inventaire.

Coût : 6 planches de l'essence choisie (ou 6 lingots de fer pour la porte en fer forgé) + 1 lingot de fer pour la serrure + 1 lingot pour la clé (fer, cuivre ou or).

### Machine à clés
- **Forger 2 clés vierges** : poser 1 lingot de fer, de cuivre ou d'or dans l'emplacement du bas.
- **Dupliquer la clé** : poser la clé à copier en haut et une clé vierge en bas. On peut écrire le nom du porteur (ex. « Paul, employé »). La copie prend la matière de la clé vierge et la clé d'origine est rendue.

Les objets laissés dans la machine sont rendus quand on la ferme.

## Règles des portes à clé
- Pour ouvrir, il faut **tenir la clé en main** (main principale ou secondaire).
- Si on n'a pas de clé en main : « Cette porte est verrouillée. Il vous faut une clé en main pour l'ouvrir. »
- Avec une mauvaise clé : « Ce n'est pas la bonne clé. »
- Avec une clé vierge : un message explique qu'elle doit être taillée à la machine.
- Ni la redstone, ni les villageois, ni les zombies, ni les charges de vent ne peuvent l'ouvrir. Les zombies ne peuvent pas la défoncer.
- Démonter la porte demande d'avoir la bonne clé dans l'inventaire. Les joueurs en créatif et les opérateurs (niveau 2+) ne sont pas bloqués.
- La porte démontée **garde sa serrure** : une fois reposée, les mêmes clés l'ouvrent toujours.
- Résistance aux explosions : 1200, comme l'obsidienne.
- Une porte prise dans le menu créatif n'a pas de serrure : elle s'ajuste à la première clé utilisée dessus.

Chaque clé affiche dans son infobulle le nom de la serrure, son numéro gravé (4 caractères) et son porteur.

## Technique
- Mod ID : `citizenmenuiserie` — paquet `fr.citizen.menuiserie`
- La serrure est un composant de données `citizenmenuiserie:lock_data` (UUID, nom, porteur), stocké sur les clés et les items de porte, et dans un bloc-entité sur la moitié basse de la porte.
- Réseau : 2 paquets client vers serveur (`craft_door`, `key_machine`). Le serveur vérifie toujours le menu ouvert, la distance et les matériaux.
- Pas de base de données ni de configuration.

## Compatibilité WorldGuard / protections de zone
Les portes à clé passent **avant** WorldGuard (et les autres protections de zone) : le clic droit sur une porte à clé est géré en priorité maximale par le mod, même si un plugin l'a déjà bloqué. La porte reste protégée par **sa clé** : sans la bonne clé en main, elle ne s'ouvre pas. Tous les autres blocs restent protégés normalement par WorldGuard.
