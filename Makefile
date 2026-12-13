.DEFAULT_GOAL := run
.PHONY: run

# Node handles the OS-specific port cleanup and starts both app processes.
run:
	@node scripts/run-dev.mjs
