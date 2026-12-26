# Presentation layer

UI components, pages, and view-specific hooks.

This layer depends on Application and Domain. It must not call Infrastructure adapters directly from deep component trees without going through application use cases when business rules are involved.
