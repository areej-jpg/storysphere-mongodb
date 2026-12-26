# Database

MongoDB assets and collection conventions for StorySphere.

## Layout

| Path          | Purpose                                      |
|---------------|----------------------------------------------|
| `collections/` | MongoDB collection and index definitions |

## Core collections

| Collection | Role |
|------------|------|
| `users` | Accounts and profiles |
| `authors` / `directors` | People catalogs |
| `genres` | Shared genre catalog |
| `books` / `movies` | Primary works |
| `ratings` / `reviews` | User scores and text |
| `review_likes` / `review_comments` | Review engagement |
| `libraries` / `library_items` | User collections |
| `adaptations` | Book-to-movie adaptation links |
| `user_follows` | Profile social graph |

## Conventions

1. Domain models must not depend on MongoDB types.
2. Numeric `_id` values are generated through the `sequences` collection.
3. Development seed data is created by `MongoDataSeeder`.
4. Ratings and library items target exactly one work with `bookId` or `movieId`.

## Apply locally

```bash
docker compose up -d mongodb
```
