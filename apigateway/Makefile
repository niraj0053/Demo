# ===== KrakenD Project Makefile =====
# Run `make help` to see all commands.

# --- Config ---
PY        ?= python3
SCRIPTS   := scripts
SERVICES  := services
CONFIG    := krakend.json
BACKUP    := krakend.bkp.json

# Colors (optional)
CYAN  := \033[36m
GREEN := \033[32m
YELL  := \033[33m
RED   := \033[31m
BOLD  := \033[1m
RESET := \033[0m

.PHONY: help merge add validate ratelimit check-layout show-paths

help:
	@echo ""
	@echo "$(BOLD)Krakend Make targets$(RESET)"
	@echo "  $(CYAN)make merge$(RESET)      Merge all $(SERVICES)/krakend_*.json -> $(CONFIG) (backup -> $(BACKUP))"
	@echo "  $(CYAN)make add$(RESET)        Interactively add an endpoint to a service JSON (autocorrect service names)"
	@echo "  $(CYAN)make validate$(RESET)   Update validation/cel block across merged $(CONFIG)"
	@echo "  $(CYAN)make ratelimit$(RESET)  Add router rate-limit block to one/all service JSONs"
	@echo "  $(CYAN)make show-paths$(RESET) Print resolved paths"
	@echo "  $(CYAN)make check-layout$(RESET) Check project layout sanity"
	@echo "  $(CYAN)make update$(RESET)     Interactively update an endpoint in a service JSON"
	@echo "  $(CYAN)make endpoint-check$(RESET) Check endpoints in service JSON(s) for common issues"
	@echo ""

show-paths:
	@echo "Repo root:        $$(pwd)"
	@echo "Scripts dir:      $(SCRIPTS)"
	@echo "Services dir:     $(SERVICES)"
	@echo "Merged config:    $(CONFIG)"
	@echo "Backup config:    $(BACKUP)"

# --- Main actions ---
merge: check-layout
	@echo "$(YELL)Merging services/*.json into $(CONFIG)...$(RESET)"
	@$(PY) $(SCRIPTS)/merge_hosts.py

add: check-layout
	@echo "$(YELL)Adding endpoint to a service JSON...$(RESET)"
	@$(PY) $(SCRIPTS)/add_endpoint.py

validate: check-layout
	@echo "$(YELL)Updating validation/cel in merged $(CONFIG)...$(RESET)"
	@$(PY) $(SCRIPTS)/update_validation.py

ratelimit: check-layout
	@echo "$(YELL)Adding router rate-limit to service JSON(s)...$(RESET)"
	@$(PY) $(SCRIPTS)/krakend.ratelimit.add.py

update: check-layout
	@echo "$(YELL)Updating an endpoint in a service JSON...$(RESET)"
	@$(PY) $(SCRIPTS)/update_endpoint.py

endpoint-check: check-layout
	@echo "$(YELL)Checking endpoints in service JSON(s)...$(RESET)"
	@$(PY) $(SCRIPTS)/endpoint_check.py