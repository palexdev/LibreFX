# Contributing to LibreFX

LibreFX takes contributions as pull requests on GitHub. My time for LibreFX is limited, so reviews can take a while.

## What fits

- Fixes and improvements for Linux, Windows and macOS. LibreFX is built and tested only on these platforms and I can't test iOS and Android, so I'm not sure yet about changes for them: open a discussion before working on one.
- The `javafx.web` and `javafx.media` modules are not published for now: before working on them, ask in a discussion.
- The public API can only grow: an application that works with OpenJFX must keep working with LibreFX. See [Following OpenJFX](README.md#following-openjfx).
- Backports of OpenJFX fixes are welcome: say which OpenJFX commit or pull request they come from.

## Pull requests

- Base the pull request on the current release branch, now `release/27`.
- One topic per pull request, so that each one can be reviewed and merged on its own. A topic can touch several modules. If your change needs a fix that is a topic of its own, send the fix as a separate pull request, say so in the description of yours and keep yours as a draft until the fix is merged.
- Describe what the change fixes, how to reproduce the problem and where you tested it: the operating system and its version, on Linux the desktop and whether it runs on X11 or Wayland, and the rendering pipeline when it matters. For changes to rendering or text, add screenshots from before and after.
- Add tests when you can.

## Checks

The pre-submit build and tests run on every pull request, on Linux, Windows and macOS, after I approve the run. Just to be clear, it is not a matter of trust: the run executes the code of the pull request on GitHub's machines, and this approval is how GitHub prevents their abuse. It also lets me start the runs when the runners, which are shared with my other projects, are free. Pull requests are reviewed once their checks pass.

## Building

LibreFX builds like OpenJFX, see [Building](README.md#building).

## Bugs and questions

Report bugs as issues, with the LibreFX version, the operating system, on Linux the desktop and X11 or Wayland, and a small example that reproduces the problem.

Questions and ideas go to [Discussions](https://github.com/palexdev/LibreFX/discussions).

## Security

Do not report vulnerabilities in public issues: see [SECURITY.md](SECURITY.md).
