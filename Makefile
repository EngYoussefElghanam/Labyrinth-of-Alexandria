SHELL := /bin/bash
.SHELLFLAGS := -eu -o pipefail -c

.PHONY: run

# Start both application parts with one command: make run
run:
	@command -v fuser >/dev/null || { echo "fuser is required (install the psmisc package)."; exit 1; }
	@if [ ! -d client/node_modules ]; then npm --prefix client ci; fi
	@fuser -k 4200/tcp 8080/tcp >/dev/null 2>&1 || true
	@sleep 1
	@mvn -f server/pom.xml spring-boot:run & backend_pid=$$!; \
	 npm --prefix client start & client_pid=$$!; \
	 cleanup() { trap - INT TERM EXIT; kill "$$backend_pid" "$$client_pid" 2>/dev/null || true; fuser -k 4200/tcp 8080/tcp >/dev/null 2>&1 || true; wait "$$backend_pid" "$$client_pid" 2>/dev/null || true; }; \
	 trap cleanup INT TERM EXIT; \
	 wait -n "$$backend_pid" "$$client_pid"
