# School Estate Management System — KMM Mobile App (`school-estate-mobile`)

Kotlin Multiplatform Mobile (KMM) + Compose Multiplatform application for Android and iOS serving **Teachers**, **Students**, and **Parents**.

## Features
- **Unified Multi-Tenant Login**: Detects organization automatically and presents **Continue as Teacher / Continue as Parent** for dual-role users (Administrative/Finance/HoD/Developer logins are rejected as web-only by the backend).
- **24-Hour Mobile Session with 1-Hour Refresh Revalidation**: Access tokens expire every 1 hour and are seamlessly rotated via the device-bound 24-hour refresh token (`TokenStore` + `SchoolApiClient`).
- **Device-Bound Security**: Sends platform-specific `X-Device-Fingerprint`, `X-Device-Name`, and `X-Client-Timezone` headers via `expect/actual DeviceContext` (Android `Build` & iOS `UIDevice`).
- **Dynamic White-Label Theme**: Applies each school's primary, secondary, and accent colors automatically.
- **Role-Scoped Portals**:
  - **Teacher**: Scoped classes, units, students, quick assignment publishing, exam marks.
  - **Student**: Scheduled exam papers, exam results, assignment submissions.
  - **Parent**: Linked children's results, fee invoices & balance summary, and student savings accounts.
