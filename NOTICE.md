# Notices and upstream conditions

EmberCraft is an unofficial modified launcher project based on the
Zalith Launcher 2 codebase, which itself uses PojavLauncher as its
launching-engine foundation.

- Upstream project: https://github.com/ZalithLauncher/ZalithLauncher2
- Maintainer's source mirror inspected for this bootstrap:
  https://github.com/zaharieraul131-png/Zalith-Memory-Plus
- Upstream license: GNU GPL version 3 (GPL-3.0).
- The upstream README states additional terms under GPLv3 section 7.

## Required distinction and attribution

The upstream project requires modified versions to use a reasonably
different name/version, not use "ZalithLauncher" or "ZL" in the modified
product name, and clearly identify the application as an "Unofficial
Modified Version" on its startup screen or main interface. EmberCraft
uses a distinct project name. The required in-app notice must be
implemented before distributing a build.

Do not remove upstream copyright notices. Preserve applicable source
headers and third-party notices when upstream files are incorporated.

## Excluded proprietary documents

The upstream README identifies its User Agreement and Privacy Policy as
proprietary documents not covered by GPL-3.0. Do not copy, bundle,
reproduce, or imitate those documents. EmberCraft must author its own
legal documents if it needs them.

## Third-party components

The launcher tree contains multiple third-party libraries and native
components. Their individual licenses must be audited and retained
before redistribution. This notice does not relicense independent
third-party components.

## Source and security hygiene

The source mirror inspected during bootstrap contains hard-coded default
signing credentials in a Gradle properties file. Those values are not
reproduced here. Treat them as compromised: never reuse them, remove
them from any new build configuration, and use private, locally supplied
or CI-managed signing credentials. Do not commit keystores, tokens, API
keys, OAuth secrets, or passwords.
