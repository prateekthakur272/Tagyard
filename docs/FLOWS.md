# Flows

## Navigation

```mermaid
flowchart TD
    Apps --> Page[App page]
    Updates --> Page
    Page --> Description
    Page --> Versions[Previous versions]
    Settings --> Licenses[Open source licenses]
    Notification[Update notification] --> Updates
```

**Apps**, **Updates** and **Settings** are the bottom bar tabs.

## Install lifecycle

```mermaid
stateDiagram-v2
    [*] --> Downloading
    Downloading --> Queued
    Queued --> Installing
    Installing --> AwaitingConfirmation
    AwaitingConfirmation --> Installing
    Installing --> Installed
    Downloading --> Failed
    Installing --> Failed
    Failed --> Downloading: Retry
```
