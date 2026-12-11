# How to release

The documentation lives on [www.awaitility.org](https://www.awaitility.org), built from `site/` in the
[awaitility.github.io](https://github.com/awaitility/awaitility.github.io) repository.

1. Update `changelog.txt` with the date of the release.
1. Switch to Java 8. The script asks before it continues with another JDK.
1. Run `./mvn_release.sh` and follow the instructions. It checks the working tree and the tag before it changes anything.
    * If the build fails because of missing dependencies, run:
        1. `mvn install -Prelease -DskipTests=true`
        1. `mvn release:prepare -Prelease -Dresume`
        1. `mvn release:perform -Prelease`
1. The test-only modules are excluded from the Sonatype deployment automatically, so you don't need to remove them before the release.
1. When the release is on Maven Central, generate the Javadoc by running `./generate_javadoc.sh` and entering the released version.
1. Update the site, in a clone of awaitility.github.io:
    1. Set the new version in `site/src/version.mjs`. Docs pages write the version as `%AWAITILITY_VERSION%`, so they follow.
    1. Add a news file to `site/src/content/news/`, named `YYYY-MM-DD-<version>.md`, with a `title` and a `date`.
    1. For a release with release notes, add its page to `site/src/content/docs/release-notes/`.
    1. Run `npm run check` in `site/`, then commit and push to `master`.
1. Add a News entry to `README.md` and update its Javadoc link.
1. Send a message to the mailing list and announce the release.

The release is synced to Maven Central automatically.
