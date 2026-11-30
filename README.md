# prezius-hallmarking-scs

Prezius Hallmarking records hallmarking work on precious-metal order positions at the Swiss Federal Office for Customs and Border Security. It links the type, method, tool reference and completion state to the related order position.

## Features

- Create and update hallmarking records for order positions.
- Record hallmarking type, method and tool reference.
- Retrieve position details and mark hallmarking work as complete.

## Build and usage

Use Java 25, Maven and Node.js 22 with npm. Run `mvn verify` from the repository root to build and test the modules. The Angular application is in `prezius-hallmarking-ui`; its `package.json` provides build, test and development-server commands.

Builds require access to the configured artifact repositories. Configure database, messaging, authentication and connected order services before starting the executable backend JAR. The published source does not include a complete deployment environment.

## Contributions

This repository is published for transparency. We do not accept contributions from the public. See [CONTRIBUTING.md](CONTRIBUTING.md) for details.

## License

Licensed under the [Apache License 2.0](LICENSE).
See [third-party licenses](THIRD-PARTY-LICENSES.md) for dependency notices.
