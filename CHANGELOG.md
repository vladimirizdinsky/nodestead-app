# Changelog

## [0.4.0](https://github.com/vladimirizdinsky/nodestead-app/compare/v0.3.0...v0.4.0) (2026-12-26)


### Features

* **onboarding:** connect screen in the new design ([#108](https://github.com/vladimirizdinsky/nodestead-app/issues/108)) ([734bf70](https://github.com/vladimirizdinsky/nodestead-app/commit/734bf7017302d6f65f70b0173e5f2583760f9435))
* **ui:** add core:ui module with the Nodestead palette ([#103](https://github.com/vladimirizdinsky/nodestead-app/issues/103)) ([0677059](https://github.com/vladimirizdinsky/nodestead-app/commit/067705998f61adb59f895234dc038466ace5f5c1))
* **ui:** add shared core:ui components ([#104](https://github.com/vladimirizdinsky/nodestead-app/issues/104)) ([bf3733c](https://github.com/vladimirizdinsky/nodestead-app/commit/bf3733c29832f6bd1f53b5fbc5a0745b48b77fb3))


### Bug Fixes

* **onboarding:** keep the Join button reachable with the keyboard open ([#99](https://github.com/vladimirizdinsky/nodestead-app/issues/99)) ([3235811](https://github.com/vladimirizdinsky/nodestead-app/commit/323581176e067a0bd34249d14d2e2ba4e4d4704d))

## [0.3.0](https://github.com/vladimirizdinsky/nodestead-app/compare/v0.2.0...v0.3.0) (2026-12-22)


### Features

* add core:localnetwork module (local address rule, local network permission) ([#95](https://github.com/vladimirizdinsky/nodestead-app/issues/95)) ([f7d461f](https://github.com/vladimirizdinsky/nodestead-app/commit/f7d461ff7076f7bf6adb728338a1d26f2fbcaecc))


### Bug Fixes

* explain missing local network access with a saved session ([#97](https://github.com/vladimirizdinsky/nodestead-app/issues/97)) ([b25adfa](https://github.com/vladimirizdinsky/nodestead-app/commit/b25adfa7f115bad760a7d7fdc6897057cfece437))
* request local network access when joining a local server ([#98](https://github.com/vladimirizdinsky/nodestead-app/issues/98)) ([2978b0e](https://github.com/vladimirizdinsky/nodestead-app/commit/2978b0ea671bd778b1c8547fb058e66c2a8dc883))

## [0.2.0](https://github.com/vladimirizdinsky/nodestead-app/compare/v0.1.1...v0.2.0) (2026-12-22)


### Features

* admin – list users and revoke them (feature:users) ([#75](https://github.com/vladimirizdinsky/nodestead-app/issues/75)) ([ad2dc7a](https://github.com/vladimirizdinsky/nodestead-app/commit/ad2dc7abb5e941f149fd4bf6d0feff4ee2b444b6))
* admin invite screen with QR code (feature:users) ([#71](https://github.com/vladimirizdinsky/nodestead-app/issues/71)) ([e0ac168](https://github.com/vladimirizdinsky/nodestead-app/commit/e0ac168585793410be69cece7bc2a908d20c7f48))
* **api:** API client with GET /api/status and maintenance 503 parsing ([#35](https://github.com/vladimirizdinsky/nodestead-app/issues/35)) ([2134b54](https://github.com/vladimirizdinsky/nodestead-app/commit/2134b54bbc1372520b8cad446e0052b116db32b6))
* maintenance screen with status check on start/resume and retry ([#46](https://github.com/vladimirizdinsky/nodestead-app/issues/46)) ([454b9e4](https://github.com/vladimirizdinsky/nodestead-app/commit/454b9e441bed875e89d296ef106e0ef3b4b3bf32))
* **onboarding:** join a server with an invitation link ([#63](https://github.com/vladimirizdinsky/nodestead-app/issues/63)) ([3842fb9](https://github.com/vladimirizdinsky/nodestead-app/commit/3842fb935ef7e8c38e5b88e8958c8c752d89f639))
* open invitations from the nodestead:// deep link ([#72](https://github.com/vladimirizdinsky/nodestead-app/issues/72)) ([286343e](https://github.com/vladimirizdinsky/nodestead-app/commit/286343eb5326fe6619eba6afd2e883668bb3560f))
* QR scanner on the onboarding screen ([#70](https://github.com/vladimirizdinsky/nodestead-app/issues/70)) ([48ad10f](https://github.com/vladimirizdinsky/nodestead-app/commit/48ad10fcabeba35cf261496ac417e183e766b405))
* **session:** secure session storage and authenticated API client ([#61](https://github.com/vladimirizdinsky/nodestead-app/issues/61)) ([3e6d886](https://github.com/vladimirizdinsky/nodestead-app/commit/3e6d8869ba5c007766f8c983f12b06d4421f139b))
* texts in Compose resources, English and Slovak ([#69](https://github.com/vladimirizdinsky/nodestead-app/issues/69)) ([a561dab](https://github.com/vladimirizdinsky/nodestead-app/commit/a561dabe8a5720d9f1e5dbcf5430c79c4833788d))
* texts without "invitation" – connection link instead ([#74](https://github.com/vladimirizdinsky/nodestead-app/issues/74)) ([1bb1f1a](https://github.com/vladimirizdinsky/nodestead-app/commit/1bb1f1a070d1f71509a3e03187981c5a64edb76b))


### Bug Fixes

* Claude Action ignores the approved label on epics ([#24](https://github.com/vladimirizdinsky/nodestead-app/issues/24)) ([060915d](https://github.com/vladimirizdinsky/nodestead-app/commit/060915d4ad702e064e506bb9d8fc1f896a5f25a8))
* Claude Action waits for blocked issues ([#27](https://github.com/vladimirizdinsky/nodestead-app/issues/27)) ([9be5cf1](https://github.com/vladimirizdinsky/nodestead-app/commit/9be5cf146394ff44675b48d829a353698ddcd53f))

## [0.1.1](https://github.com/vladimirizdinsky/nodestead-app/compare/v0.1.0...v0.1.1) (2026-12-09)


### Bug Fixes

* Claude Action commits authored as claude[bot] ([#14](https://github.com/vladimirizdinsky/nodestead-app/issues/14)) ([6d76680](https://github.com/vladimirizdinsky/nodestead-app/commit/6d766808483138c90428efe59fa8c615d33d303c))
* Claude workflow – push as claude[bot] and job-level concurrency ([#11](https://github.com/vladimirizdinsky/nodestead-app/issues/11)) ([e442a4f](https://github.com/vladimirizdinsky/nodestead-app/commit/e442a4f111c6bbc83265646058da9261ad0fe7e6))
