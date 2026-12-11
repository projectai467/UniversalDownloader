# Project structure

```text
source/
├── android/
│   ├── app/                         # Android application shell, navigation, Hilt root
│   ├── core/
│   │   ├── common/                  # Shared result and error primitives
│   │   ├── data/                    # Data-layer composition boundary
│   │   ├── database/                # Room database configuration
│   │   ├── domain/                  # Domain contracts and use cases
│   │   └── network/                 # Retrofit, OkHttp, API configuration
│   ├── feature/home/                # Phase 1 landing screen and ViewModel boundary
│   └── build.gradle.kts
├── backend/
│   ├── src/
│   │   ├── adapters/                # External provider adapter boundaries
│   │   ├── config/                  # Environment parsing and logger
│   │   ├── controllers/             # HTTP-to-service orchestration
│   │   ├── middleware/              # Error, not-found, and request middleware
│   │   ├── repositories/            # Platform and provider boundaries
│   │   ├── routes/                  # Versioned REST route composition
│   │   ├── services/                # URL, platform, and inspection services
│   │   ├── types/                   # Backend shared types
│   │   └── validators/              # Zod request contracts
│   │   ├── app.ts                   # Express app factory
│   │   └── server.ts                # Process entry point
│   └── package.json
├── docs/
└── README.md
```

Modules are deliberately small at this stage. New feature work should add a domain contract first, then data implementation, then presentation wiring. Avoid moving backend business logic into route declarations.
