# Glossaire — modèle logistique

Le modèle est dans `XmasTown.java` : des `record` de données brutes, aucune logique.
Les termes viennent des trois documents de `documents/`, cités ici comme **LO** (letter office),
**W3** (workshop 3) et **D** (dispatch).

## Acteurs

| Terme | Définition | Source |
|---|---|---|
| `Operator` | Un habitant qui agit dans un `Service`. Porte un `name`, rien d'autre : c'est le **rôle** qui distingue les implémentations. | Juniper, Pip, Wren, Santa |
| `Reader` | Operator qui lit une lettre reçue. | LO « Read by: Juniper » |
| `Maker` | Operator qui fabrique un `RequestedItem`. | W3 « Made by: Pip » |
| `Checker` | Operator qui contrôle l'item fabriqué. | W3 « Checked by: Wren » |
| `Sender` | Operator qui expédie le colis. | D « Sender: Santa » |
| `Child` | L'enfant qui écrit la lettre et reçoit le cadeau : `name`, `age`, `address`. | LO « From: Mia, 7 » ; D « Recipient: Mia » |
| `Address` | Adresse postale de l'enfant, une seule ligne de texte. | LO « Home: 14 Linnu tee, Tallinn » |

Un même habitant peut tenir plusieurs rôles : Wren est `Checker` en W3 et charge le traîneau en D.
Les rôles sont donc des types distincts, pas des sous-ensembles d'habitants. Même raisonnement pour
`Address` et `Location` : une seule `String` chacun, mais deux concepts qu'on ne veut pas voir
interchangeables à l'appel.

## Organisation

| Terme | Définition | Source |
|---|---|---|
| `Service` | Une unité de travail de Christmas Town : son `name`, ses `members` et ses `locations`. | les trois en-têtes : LETTER OFFICE, WORKSHOP 3, DISPATCH |
| `Members` | L'effectif d'un `Service` : l'ensemble de ses `Operator`. | les personnes nommées dans chaque document |
| `Locations` | Les points physiques d'un `Service` : l'ensemble de ses `Location`. Un service occupe plusieurs emplacements. | D « From: Dock 6 », rattaché à DISPATCH |
| `XmasTown.services` | La ville = l'ensemble de ses services. | — |
| `XmasTown.orders` | La ville = l'ensemble de ses commandes. C'est là que vit le suivi, pas dans les services. | LO « Order 88231 » ; W3 « Order 88231-B » |

## Flux

| Terme | Définition | Source |
|---|---|---|
| `Letter` | Une lettre reçue au letter office : `code`, `receptionDate`, l'enfant `emitter`, son `reader`, et **un seul** `wish`. | LO (tout le document) |
| `RequestedItem` | Un lot de fabrication : un `name` d'objet, une `quantity`, les `letters` qu'il couvre, son `maker`, son `checker`, sa `dueOnDate`. Pas de `reader` : la lecture est un fait de la lettre. | W3 « Item: wooden train · Qty: 3 · Covers: 88231, 88307, 88412 » |
| `Sent` | Un envoi : `sentCode`, `sentDate`, l'enfant destinataire, le `sender`, le `sentFrom` d'où il part et le `parcel` qui le contient. | D « Slip 4412 · Date: 24 Dec » |
| `Parcel` | Le contenant physique : son `code` et son `weight` **en kilogrammes**. | D « Parcel PK-0042 (1.2 kg) » |
| `Location` | Un emplacement nommé dans la ville, une ligne de texte. Sert deux fois : les `locations` d'un `Service`, et le `sentFrom` d'un envoi. | D « From: Dock 6 » |
| `Order` | Le numéro de commande qui suit le cadeau de bout en bout, avec son `status`. | LO « Order 88231 » ; W3 « Order 88231-B » |
| `Status` | L'avancement d'un `Order` : `NEW`, `ACCEPTED`, `REJECTED`, `DONE`, `DISPATCHED`, `DELIVERED`. | LO « Accepted », W3 « Done », D « Delivered » |

## Règles tenues par le modèle

- **Une lettre, un souhait.** `Letter.wish` est un `RequestedItem` singulier, pas une collection
  (LO « Rule: one wish per letter »).
- **Un lot couvre plusieurs lettres.** `RequestedItem.letters` est un `Set` : la commande 88231-B
  fabrique 3 trains pour les lettres 88231, 88307 et 88412. La relation lettre ↔ item est donc
  1 → 1 dans un sens, 1 → n dans l'autre.
- **Un numéro de commande, des suffixes.** 88231 au letter office devient 88231-B à l'atelier :
  le `code` d'`Order` est la clé qui relie les trois documents.
- **Le suivi est au niveau de la ville.** `XmasTown.orders` tient les commandes et leur `status` ;
  aucun `Service` ne détient le statut de ce qui le traverse. Les trois documents affichent chacun
  un statut, mais c'est le même objet vu à trois étapes.
- **`REJECTED` est un terminal, pas une étape.** Il sort du chemin `NEW → ACCEPTED → DONE →
  DISPATCHED → DELIVERED` au lieu de s'y insérer.

#  🤖 Observations de l'agent 🤖 
## Points ouverts 

Deux choses que le modèle ne tranche pas encore, à décider avant d'y ajouter du comportement :

1. **Le lien `Order` ↔ `Letter` ↔ `Sent` n'est qu'une `String`.** La ville tient ses `orders`,
   mais `Letter.code` et `Sent.sentCode` portent des codes en parallèle, sans type commun :
   rien n'empêche de rapprocher 88231 de 4412. Et le suffixe (88231 → 88231-B) veut dire qu'un
   code de commande n'est pas une égalité de chaînes. À trancher si on veut naviguer le flux.
2. **Statuts non observés** : `NEW`, `REJECTED` et `DISPATCHED` ne viennent d'aucun des trois
   documents — ils complètent le cycle de vie par déduction. `REJECTED` en particulier n'a pas
   de source : rien dans l'énoncé ne dit qu'une lettre ou une commande peut être refusée.

## Hors modèle

Deux faits du dispatch restent dehors : le **traîneau 3** qui transporte le colis, et le fait que
**Wren charge** le traîneau (« Loaded by »). Le premier demanderait un véhicule et son chargement,
le second un rôle `Loader` de plus — rien dans l'énoncé n'en a besoin pour l'instant.
