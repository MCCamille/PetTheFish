# PetTheFish

## Équipe
- EL AROUI Aya
- MARTEL Léa
- MOURONVAL Camille

## Le projet
PetTheFish est une API REST dans laquelle on s'occupe d'un poisson.
Le but est de le garder en vie : on choisit les actions à faire, qui changent sa faim,
sa soif, son sommeil, son moral et son argent. La partie est perdue quand le poisson meurt.

Technologies : Java 21, Spring Boot, PostgreSQL, Docker.
Architecture par couches : controller → service → repository → entity, avec des DTO pour les échanges.

## Lancer le projet
Il faut Docker et Docker Compose.

```bash
docker compose up --build
```

- API : http://localhost:8080
- Swagger : http://localhost:8080/swagger-ui.html
- Adminer : http://localhost:8081

Pour repartir d'une base vide (efface toutes les données) : `docker compose down -v`

## Connexion
`POST /api/auth/login`

```json
{ "username": "admin", "password": "admin123" }
```

La réponse contient un `token`, valable 1 heure. Il faut l'envoyer avec les autres requêtes :

```
Authorization: Bearer <token>
```

## Documentation de l'API

### Poissons

| Méthode | URL | Description |
|---|---|---|
| POST | `/fish` | Créer un poisson |
| GET | `/fish` | Lister les poissons |
| GET | `/fish/{id}` | Voir un poisson |
| PUT | `/fish/{id}` | Modifier son nom |
| DELETE | `/fish/{id}` | Supprimer un poisson (l'historique reste en base) |
| POST | `/fish/{id}/actions` | Faire une action |
| GET | `/fish/{id}/actions` | Voir l'historique des actions |
| POST | `/fish/{id}/next-day` | Passer au jour suivant |

Créer ou modifier :
```json
{ "name": "Nemo" }
```

Faire une action (`id` du type d'action) :
```json
{ "actionType": { "id": 1 } }
```

### Types d'action

| Méthode | URL | Description |
|---|---|---|
| GET | `/action-types` | Lister les types d'action |
| POST | `/action-types` | Créer un type d'action |

```json
{
  "code": "WORK",
  "name": "Travailler",
  "longAction": true,
  "hungerDelta": -10,
  "thirstDelta": -10,
  "sleepDelta": -10,
  "mentalHealthDelta": -5,
  "moneyDelta": 20
}
```

## Règles du jeu
- Un poisson commence avec 100 en faim, soif, sommeil et moral, et 0 d'argent. Plus la valeur est haute, mieux il va.
- Maximum 2 actions longues par jour.
- Une action payante est refusée sans assez d'argent.
- Passer au jour suivant retire 20 en faim, 25 en soif et 15 en sommeil.
- Le poisson meurt quand une de ses jauges tombe à 0.
