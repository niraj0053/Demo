## Context

<!-- Background and current state -->

## Goals / Non-Goals

**Goals:**
<!-- What this design aims to achieve -->

**Non-Goals:**
<!-- What is explicitly out of scope -->

## Decisions

<!-- Key design decisions and rationale -->

## Risks / Trade-offs

<!-- Known risks and trade-offs -->

## 🔗 Upstream Error Handling

<!--
NOTE: Add this section ONLY when the change adds, modifies or newly calls an outbound upstream
client under infrastructure/** (Rest*Service / WebClient / RestTemplate). Otherwise delete it.
Keep it just above HTTP Status Code Mapping. Rows per client method: 404, other 4xx, 5xx,
timeout (with value), connection reset. EVERY upstream failure throws UpstreamServerException
(common customException) with a DefinedErrorCodes code as its message. Never Spring/Netty
defaults, never NoSuchElementException etc. Every code here must also be in HTTP Status Code Mapping.
-->

| Upstream | Client method | Status / fault | Exception | Error code |
|----------|---------------|----------------|-----------|------------|
| <service> | <Client.method> | <404 / other 4xx / 5xx / timeout (Ns) / connection reset> | UpstreamServerException | <ERROR_CODE> |

## 🌐 HTTP Status Code Mapping

<!--
NOTE: Add this section ONLY when the design / generated code must be callable from the
ports/adapter web service layer (@RestController under ports/adapter/**). Otherwise delete it.
Keep it as the LAST section. One row per exception / error code the endpoint can surface.
Example: not found -> 404, already exists -> 409, required/format/length -> 400,
business-rule violation -> 422, unexpected -> 500.
-->

| Endpoint | Exception / Error code | HTTP status |
|----------|------------------------|-------------|
| <METHOD /path> | <ERROR_CODE> | <status> |
