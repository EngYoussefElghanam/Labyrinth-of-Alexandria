SHELL := /bin/bash
.SHELLFLAGS := -eu -o pipefail -c

.DEFAULT_GOAL := run

.PHONY: run

# Start both application parts with one command: make
run:
	@command -v mvn >/dev/null || { echo "Maven is required."; exit 1; }
	@command -v npm >/dev/null || { echo "npm is required."; exit 1; }
	@command -v lsof >/dev/null || { echo "lsof is required."; exit 1; }
	@if [ ! -d client/node_modules ]; then npm --prefix client ci; fi
	@for port in 4200 8080; do \
		if lsof -nP -iTCP:$$port -sTCP:LISTEN -t >/dev/null 2>&1; then \
			echo "Port $$port is already in use."; \
			exit 1; \
		fi; \
	done
	@set -eu; \
	set -m; \
	mvn -f server/pom.xml spring-boot:run & backend_pid=$$!; \
	npm --prefix client start & client_pid=$$!; \
	cleanup() { \
		trap - INT TERM EXIT; \
		echo ""; \
		echo "Stopping Labyrinth of Alexandria..."; \
		kill -TERM -- "-$$backend_pid" "-$$client_pid" 2>/dev/null || true; \
		wait "$$backend_pid" "$$client_pid" 2>/dev/null || true; \
	}; \
	trap cleanup EXIT; \
	trap 'exit 130' INT; \
	trap 'exit 143' TERM; \
	while kill -0 "$$backend_pid" 2>/dev/null && kill -0 "$$client_pid" 2>/dev/null; do \
		sleep 0.5; \
	done; \
	if ! kill -0 "$$backend_pid" 2>/dev/null; then \
		wait "$$backend_pid"; \
	else \
		wait "$$client_pid"; \
	fi