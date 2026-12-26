# Architecture

StorySphere uses Clean Architecture across the frontend and backend so business rules stay independent of frameworks and delivery mechanisms.

## High-level diagram

```
┌─────────────────────────────────────────────────────────┐
│                      Presentation                        │
│   React pages/components  │  Spring REST controllers    │
└─────────────────────┬───────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────┐
│                      Application                         │
│   Use cases / services  │  DTOs / ports / orchestration │
└─────────────────────┬───────────────────────────────────┘
                      │
┌─────────────────────▼───────────────────────────────────┐
│                        Domain                            │
│         Entities, value objects, domain rules            │
└─────────────────────▲───────────────────────────────────┘
                      │ implements ports
┌─────────────────────┴───────────────────────────────────┐
│                   Infrastructure                         │
│ MongoDB adapters, HTTP clients, external integrations  │
└─────────────────────────────────────────────────────────┘
```

## Backend layers (`backend/src/main/java/com/storysphere`)

| Package            | Contents                                              |
|--------------------|-------------------------------------------------------|
| `domain`           | Entities, repository interfaces, domain exceptions    |
| `application`      | Use cases, application services, inbound/outbound ports |
| `infrastructure`   | MongoDB adapters, JWT security, configuration          |
| `presentation`     | REST controllers, request/response models, advice     |

## Frontend layers (`frontend/src`)

| Folder             | Contents                                              |
|--------------------|-------------------------------------------------------|
| `domain`           | Types, domain models, pure business helpers           |
| `application`      | Use-case hooks/services, app-level contracts          |
| `infrastructure`   | API clients, storage, third-party adapters            |
| `presentation`     | Pages, components, hooks tied to UI                   |

## Database

MongoDB collections live under the `storysphere` database. The backend infrastructure layer maps domain repository ports onto MongoDB documents using
`MongoTemplate`; the domain never depends on MongoDB types. Numeric IDs are allocated from the
`sequences` collection.

## Dependency rule

- Domain has **no** outward dependencies.
- Application depends only on Domain.
- Infrastructure and Presentation depend on Application/Domain, never the reverse.
