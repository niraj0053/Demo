# The YAML files explained — for a non-technical reader

This guide explains every configuration file we created for running iWallet on K3s, line by line,
in plain English. You do not need to know programming to follow it.

---

## Part 1 — The story in one minute

iWallet is made of several small programs (we call them **services**):

- a **gateway** that receives every request from the outside (the front desk),
- **Customer Management** (keeps customer information),
- **Program Management** (keeps program-manager information),
- a **database** (the filing cabinet where information is stored),
- a **message broker** called Kafka (the internal mail room where services drop notes for each other).

**Kubernetes** (K3s is a small version of it) is a manager that runs these programs for us. Instead
of a person starting each program by hand, we hand Kubernetes a set of **instruction sheets**. Those
sheets are the YAML files. Kubernetes reads them and then keeps everything running exactly as written.
If something crashes, it starts it again by itself.

**Stable and canary** are two identical copies of the application. Real users use the *stable* one.
When we want to release a new version, we install it quietly as the *canary* (named after the birds
miners once carried underground to test the air). We try it alone first, then let a **small share**
of real visitors use it (say 1 visitor in 10), watch whether anything goes wrong, and slowly raise
the share. If something looks bad, we set the share back to zero. Users always use the same address
(`https://127.0.0.1:8080`) and never choose a version themselves.

**The assembly line (Jenkins).** When a developer saves a change on the `main` branch, a robot called
**Jenkins** notices within a couple of minutes. It builds the program, packs it into a labelled box
(an **image**, with a unique tag such as `hydrogen-v1.6.0-28f0f45`), and puts the box on a shelf in a
**registry** (a private warehouse on the same computer, address `localhost:5000`). Then it installs the
new box on the floor that has **no visitors at that moment** (normally the canary; the stable floor if
the canary currently serves everybody), so real users are never disturbed. Jenkins never moves
visitors; a person does that with the dial (file 32). If someone is in the middle of moving visitors,
Jenkins refuses to install anything and says why.

## Part 2 — A building analogy for the words you will see

| Word | Think of it as | In our setup |
|---|---|---|
| **Cluster** | A shopping mall | One K3s on one computer |
| **Node** | A building of the mall (a machine) | Our single computer |
| **Namespace** | A floor of the mall | `iwallet-stable`, `iwallet-canary`, `iwallet-infra` |
| **Image** | The recipe / blueprint for a shop | `ewallet/customermgmt:hydrogen-v1.6.0` |
| **Container** | A shop built from the recipe, open for business | A running service |
| **Pod** | The shop unit Kubernetes manages (one shop, sometimes with helpers) | `customermgmt-service-...` |
| **Deployment** | A manager whose job is "always keep N copies of this shop open" | One per service |
| **StatefulSet** | Same, but for shops that must keep their belongings (database, Kafka) | `db`, `broker` |
| **Service** | A fixed phone number for a shop (even if the shop moves, the number stays) | `db`, `programmngr-service` |
| **ConfigMap** | A notice board of ordinary settings | Ports, addresses |
| **Secret** | A locked safe for passwords | Database passwords, the HTTPS key |
| **Volume / PVC** | A storage room that keeps its contents when the shop closes and reopens | Database files |
| **Probe** | A regular "are you OK?" knock on the door | Readiness / liveness checks |
| **Label** | A sticky note on something, used to find it again | `app.kubernetes.io/name: db` |
| **NetworkPolicy** | Security doors between floors | Stable and canary cannot enter each other |
| **Traefik / IngressRoute** | The main entrance guard and the signs telling visitors where to go | Sends visitors to the stable or the canary copy |
| **Kustomize** | A "photocopy and change a few words" tool | Makes the stable and canary copies from one master |
| **Canary** | Tasting a small portion before serving everyone | The new version, on the `iwallet-canary` floor |
| **Weighted splitter** (TraefikService) | A traffic light that sends 1 car in 10 down the new road | `api-gateway-weighted` |

## Part 3 — How to read a YAML file (4 rules)

1. `name: value` is one fact. Example: `name: db` means "the name is db".
2. **Indentation (spaces at the start) means "belongs to the line above".** Two extra spaces = one
   level deeper, like sub-points in a list.
3. A line starting with `-` is **one item in a list**.
4. A line starting with `#` is a **comment for humans**. Kubernetes ignores it.

Almost every file starts with the same three things:

- `apiVersion` = which edition of the form we are using (Kubernetes needs to know the format),
- `kind` = what we are creating (a Namespace, a Service, a Deployment ...),
- `metadata` = its name and sticky-note labels.

Then `spec` (specification) says **how it should behave**.

---

## Part 4 — The files, one by one

Below, each file is shown with an explanation on every line (after `#`). The explanations replace
the real comments in the files, to keep things simple.

### The folders at a glance

| Folder | What lives there |
|---|---|
| `iwallet-k3s/namespaces/` | The three "floors" (stable, canary, infra) |
| `infrastructure/db/k3s/` | The database |
| `infrastructure/mq/k3s/` | Kafka (the mail room) |
| `customerMgmt/k3s/` | Customer Management |
| `programMngrMgmt/k3s/` | Program Management |
| `apigateway/k3s/` | The gateway (front desk) |
| `iwallet-k3s/applications/` | The stable / canary "photocopy" settings |
| `iwallet-k3s/policies/network-policies/` | The security doors |
| `iwallet-k3s/routing/` | The entrance guard and the traffic splitter (how much goes to the canary) |
| `ci/` and `Jenkinsfile` | The assembly line: the Jenkins robot, the registry warehouse and the build script (see Part 4b) |

Files that are not YAML but are used alongside them: `db-credentials.env` (the passwords, kept out
of git), `initdb/*.sql` (instructions that create the database tables), `krakend.json` (the
gateway's list of 503 routes), `cert.pem` / `private_key.pem` (the gateway's HTTPS certificate).

---

### 1. `namespaces/infrastructure.yaml` — creates the shared "floor"

```yaml
apiVersion: v1                          # Standard edition of the form
kind: Namespace                         # We are creating a floor (section) of the mall
metadata:                               # Identity information follows
  name: iwallet-infra                   # The floor is called "iwallet-infra"
  labels:                               # Sticky notes on the floor
    iwallet.io/tier: infrastructure     # Note: "this floor holds the shared tools (database, Kafka)"
```

`namespaces/stable.yaml` and `canary.yaml` are the same, except:
- `name:` is `iwallet-stable` / `iwallet-canary`,
- the tier note says `application`,
- there is a second note `iwallet.io/track: stable` (or `canary`) saying which role the floor has.

---

### 2. `infrastructure/db/k3s/storageclass.yaml` — rules for the storage room

```yaml
apiVersion: storage.k8s.io/v1           # Edition of the form used for storage
kind: StorageClass                      # A "type of storage room" with its own rules
metadata:
  name: local-path-retain               # Its name: "keep the files even if the claim is deleted"
provisioner: rancher.io/local-path      # Who builds the room: K3s's built-in tool that uses this computer's disk
reclaimPolicy: Retain                   # When the booking is cancelled, DO NOT throw the contents away (protects the database)
volumeBindingMode: WaitForFirstConsumer # Only build the room once a shop that needs it exists
```

Why we made it: K3s's standard storage deletes everything when the booking is cancelled. For a
database that would be dangerous, so we made a safer type.

---

### 3. `infrastructure/db/k3s/service.yaml` — the database's phone number

```yaml
apiVersion: v1                          # Standard edition
kind: Service                           # A fixed phone number that forwards calls to the right shop
metadata:
  name: db                              # The number's name: "db" (other services call this name)
  labels:                               # Sticky notes
    app.kubernetes.io/name: db          # "this belongs to the db"
    app.kubernetes.io/part-of: iwallet  # "part of the iWallet system"
spec:
  type: ClusterIP                       # Reachable only from inside the mall (not from the outside world)
  selector:                             # How to find the shop to forward calls to:
    app.kubernetes.io/name: db          #   any pod with the sticky note "db"
  ports:
    - name: postgres                    # Name of this line
      port: 5432                        # Callers dial this number (5432 is the standard database port)
      targetPort: postgres              # ...and the call is forwarded to the shop's door named "postgres"
```

---

### 4. `infrastructure/db/k3s/statefulset.yaml` — the database itself

```yaml
apiVersion: apps/v1                     # Edition of the form for running programs
kind: StatefulSet                       # "Keep this shop open, and let it keep its belongings"
metadata:
  name: db                              # Named "db"
  labels:
    app.kubernetes.io/name: db          # Sticky notes
    app.kubernetes.io/part-of: iwallet
spec:
  serviceName: db                       # The phone number (Service) that goes with it
  replicas: 1                           # Run exactly ONE copy
  selector:
    matchLabels:
      app.kubernetes.io/name: db        # "The shops that are mine are those with the note 'db'"
  template:                             # The blueprint for each shop (pod) it creates
    metadata:
      labels:
        app.kubernetes.io/name: db      # Put these sticky notes on every pod it creates
        app.kubernetes.io/part-of: iwallet
    spec:
      terminationGracePeriodSeconds: 60 # When shutting down, give it up to 60 seconds to finish safely
      containers:                       # The list of programs in this pod
        - name: postgres                # This program is called "postgres"
          image: postgres:15            # Recipe: the standard PostgreSQL database, version 15
          imagePullPolicy: IfNotPresent # Only download the recipe if we don't already have it
          args:                         # Extra start-up instructions:
            - -c                        #   "set a setting"
            - max_connections=300       #   allow up to 300 simultaneous connections (default is 100; we have 4 apps each using up to 50)
          ports:
            - name: postgres            # Name the door "postgres"
              containerPort: 5432       # The database listens on door number 5432
          env:                          # Environment settings handed to the program:
            - name: POSTGRES_USER       #   the administrator's user name...
              valueFrom:
                secretKeyRef:           #   ...taken from the locked safe
                  name: db-credentials  #   the safe is named db-credentials
                  key: POSTGRES_USER    #   the item inside the safe
            - name: POSTGRES_PASSWORD   #   the administrator's password...
              valueFrom:
                secretKeyRef:
                  name: db-credentials  #   ...also from the safe
                  key: POSTGRES_PASSWORD
            - name: PGDATA              #   where the database keeps its files
              value: /var/lib/postgresql/data/pgdata
          volumeMounts:                 # Attach storage to folders inside the program:
            - name: data                #   the permanent storage room...
              mountPath: /var/lib/postgresql/data   # ...appears as this folder (the real database files)
            - name: initdb              #   the "first-time setup" instructions...
              mountPath: /docker-entrypoint-initdb.d # ...appear here; Postgres runs them once, the first time it starts
              readOnly: true            #   it may read them but not change them
          startupProbe:                 # "Has it finished starting?" check, while booting
            exec:                       #   run a command inside the pod:
              command: ["sh", "-c", "pg_isready -h 127.0.0.1 -U \"$POSTGRES_USER\""]  # "is the database accepting connections?"
            periodSeconds: 5            #   ask every 5 seconds
            failureThreshold: 60        #   give up after 60 failed tries (5 minutes)
          readinessProbe:               # "Ready for visitors?" check, repeated all the time
            exec:
              command: ["sh", "-c", "pg_isready -h 127.0.0.1 -U \"$POSTGRES_USER\""]  # same question
            periodSeconds: 10           #   every 10 seconds
            timeoutSeconds: 5           #   wait at most 5 seconds for the answer
          livenessProbe:                # "Is it still alive?" check; if not, restart it
            exec:
              command: ["sh", "-c", "pg_isready -h 127.0.0.1 -U \"$POSTGRES_USER\""]
            periodSeconds: 20           #   every 20 seconds
            timeoutSeconds: 5
            failureThreshold: 6         #   restart only after 6 failures in a row (so one bad moment is forgiven)
          resources:                    # How much of the computer it may use
            requests:                   #   reserved for it (guaranteed):
              cpu: 250m                 #     a quarter of one processor core
              memory: 512Mi             #     512 megabytes of memory
            limits:                     #   the maximum:
              memory: 2Gi               #     2 gigabytes; beyond this it is stopped
      volumes:                          # Storage sources for this pod
        - name: initdb                  #   the setup instructions...
          configMap:
            name: db-initdb             #   ...come from the notice board "db-initdb" (made in kustomization.yaml)
  volumeClaimTemplates:                 # "Book a private storage room for each copy":
    - metadata:
        name: data                      #   the room is called "data"
      spec:
        accessModes: ["ReadWriteOnce"]  #   one pod at a time may read and write it
        storageClassName: local-path-retain  #   use the safe "keep the files" type from file 2
        resources:
          requests:
            storage: 5Gi                #   5 gigabytes of space
```

---

### 5. `infrastructure/db/k3s/kustomization.yaml` — the packing list for the database

Kustomize reads this to know which files make up "the database" and to build two extra items.

```yaml
apiVersion: kustomize.config.k8s.io/v1beta1  # Edition of the form for Kustomize
kind: Kustomization                          # "This is a packing list"
namespace: iwallet-infra                     # Put everything on the infra floor
resources:                                   # Files to include:
  - storageclass.yaml                        #   the storage rules
  - service.yaml                             #   the phone number
  - statefulset.yaml                         #   the database itself
generatorOptions:
  disableNameSuffixHash: true                # Keep names simple (don't add random letters to the end)
secretGenerator:                             # Build a locked safe...
  - name: db-credentials                     #   named db-credentials...
    envs:
      - db-credentials.env                   #   ...from this private file (user name and password; never put in git)
configMapGenerator:                          # Build a notice board...
  - name: db-initdb                          #   named db-initdb...
    files:                                   #   ...holding these three setup files:
      - initdb/00_create_roles.sql           #     create the database users
      - initdb/customerMgmt_dump_v8.sql      #     create Customer Management's tables
      - initdb/programMngrMgmt_dump_v8.sql   #     create Program Management's tables
```

---

### 6. `infrastructure/mq/k3s/service.yaml` — Kafka's phone number

Same pattern as file 3. Differences:
- `name: broker` (the mail room is called "broker"),
- `port: 9092` and `targetPort: kafka` (Kafka's standard door number),
- the port is named `kafka`.

### 7. `infrastructure/mq/k3s/statefulset.yaml` — Kafka itself

```yaml
apiVersion: apps/v1                      # Edition for running programs
kind: StatefulSet                        # Keep it running and keep its belongings
metadata:
  name: broker                           # Named "broker" (Kafka's role is "message broker")
  labels:
    app.kubernetes.io/name: broker
    app.kubernetes.io/part-of: iwallet
spec:
  serviceName: broker                    # Its phone number
  replicas: 1                            # ONE copy (enough for a demo)
  selector:
    matchLabels:
      app.kubernetes.io/name: broker     # My pods are those with this note
  template:                              # Blueprint for the pod
    metadata:
      labels:
        app.kubernetes.io/name: broker
        app.kubernetes.io/part-of: iwallet
    spec:
      terminationGracePeriodSeconds: 60  # 60 seconds to shut down cleanly
      securityContext:                   # Safety rules for the pod:
        runAsUser: 1001                  #   run as user number 1001 (not the all-powerful "root")
        runAsGroup: 1001                 #   in group 1001
        fsGroup: 1001                    #   files on attached storage belong to group 1001
      initContainers:                    # Helpers that run FIRST, then finish, before the main program starts
        - name: copy-config              #   helper's name
          image: apache/kafka:4.1.0      #   it uses the same Kafka recipe
          imagePullPolicy: IfNotPresent
          command: ["sh", "-c", "cp -r /opt/kafka/config/. /work/config/"]  # copy Kafka's default settings into a folder we can write to (Kafka insists on a writable settings folder)
          volumeMounts:
            - name: config
              mountPath: /work/config    # the writable folder
          securityContext:
            allowPrivilegeEscalation: false  # may not gain extra powers
            capabilities:
              drop: ["ALL"]              # give up all special system powers
      containers:
        - name: kafka                    # The main program
          image: apache/kafka:4.1.0      # Recipe: Apache Kafka 4.1.0 (the same one in your original compose file)
          imagePullPolicy: IfNotPresent
          ports:
            - name: kafka
              containerPort: 9092        # Kafka's door
          env:                           # Settings (from your original compose file; changes and additions are marked below)
            - {name: KAFKA_NODE_ID, value: "1"}                         # This Kafka is member number 1
            - {name: KAFKA_PROCESS_ROLES, value: "broker,controller"}   # It plays both roles (mail room and its own manager), so no second program is needed
            - {name: KAFKA_LISTENERS, value: "PLAINTEXT://:9092,CONTROLLER://:9093"}  # Doors it listens on
            - {name: KAFKA_ADVERTISED_LISTENERS, value: "PLAINTEXT://broker.iwallet-infra.svc.cluster.local:9092"}  # CHANGE 1: the address it tells others to use (the full address, because the callers are on other floors)
            - {name: KAFKA_CONTROLLER_LISTENER_NAMES, value: "CONTROLLER"}  # Which door is for management traffic
            - {name: KAFKA_LISTENER_SECURITY_PROTOCOL_MAP, value: "CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT"}  # Both doors are unencrypted (internal only)
            - {name: KAFKA_CONTROLLER_QUORUM_VOTERS, value: "1@localhost:9093"}  # CHANGE 2: its manager is itself
            - {name: KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR, value: "1"}        # Keep 1 copy of internal records (only one Kafka exists)
            - {name: KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR, value: "1"}
            - {name: KAFKA_TRANSACTION_STATE_LOG_MIN_ISR, value: "1"}
            - {name: KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS, value: "0"}        # Don't wait before starting to hand out work
            - {name: KAFKA_NUM_PARTITIONS, value: "1"}                          # New message topics get 1 lane
            - {name: KAFKA_LOG_DIRS, value: "/var/lib/kafka/data"}              # ADDED: where messages are stored (on the permanent storage)
            - {name: KAFKA_HEAP_OPTS, value: "-Xms512m -Xmx512m"}               # ADDED: use 512 MB of memory for the program itself
          volumeMounts:
            - name: data
              mountPath: /var/lib/kafka/data   # permanent storage for messages
            - name: config
              mountPath: /opt/kafka/config     # the writable settings folder prepared by the helper
            - name: logs
              mountPath: /opt/kafka/logs       # a scratch folder for log files
          startupProbe:                  # "Finished starting?" — knock on door 9092
            tcpSocket: {port: kafka}
            periodSeconds: 5             #   every 5 seconds
            failureThreshold: 60         #   up to 5 minutes
          readinessProbe:                # "Ready?"
            tcpSocket: {port: kafka}
            periodSeconds: 10
          livenessProbe:                 # "Alive?" — restart if not
            tcpSocket: {port: kafka}
            periodSeconds: 20
            failureThreshold: 6
          securityContext:
            allowPrivilegeEscalation: false  # no extra powers
            capabilities:
              drop: ["ALL"]              # give up special system powers
          resources:
            requests:
              cpu: 250m                  # reserved: a quarter of a core
              memory: 768Mi              # reserved: 768 MB
            limits:
              memory: 1280Mi             # maximum: 1.25 GB
      volumes:                           # Temporary folders (erased when the pod is replaced; fine for settings and logs)
        - name: config
          emptyDir: {}
        - name: logs
          emptyDir: {}
  volumeClaimTemplates:                  # Permanent storage room for the messages
    - metadata:
        name: data
      spec:
        accessModes: ["ReadWriteOnce"]
        storageClassName: local-path-retain  # the keep-the-files type
        resources:
          requests:
            storage: 2Gi                 # 2 gigabytes
```

### 8. `infrastructure/mq/k3s/kustomization.yaml` — the packing list for Kafka

```yaml
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization                      # A packing list
namespace: iwallet-infra                 # Put it on the infra floor
resources:
  - service.yaml                         # include the phone number
  - statefulset.yaml                     # include Kafka itself
```

---

### 9. `customerMgmt/k3s/configmap.yaml` — Customer Management's settings notice board

```yaml
apiVersion: v1
kind: ConfigMap                          # A notice board of ordinary (non-secret) settings
metadata:
  name: customermgmt-config              # Board name
  labels:
    app.kubernetes.io/name: customermgmt-service
data:                                    # The notices (each is "setting: value")
  APM_ENABLED: "true"                    # Send performance data to the monitoring tool (that tool is not installed here, so you will see harmless errors)
  APM_SERVER_URL: http://apm-server:8200 # Address of that monitoring tool
  APM_ENV: dev                           # Label for the environment
  DB_URL: jdbc:postgresql://db.iwallet-infra.svc.cluster.local:5432/customerMgmt?useSSL=true
                                         # Where the database is: the "db" phone number on the infra floor, port 5432, database "customerMgmt"
  METRICS_ENABLED: "true"                # Publish usage statistics
  BEAN_ENABLED: "true"                   # Publish internal component information
  KAFKA_SERVER: broker.iwallet-infra.svc.cluster.local:9092   # Where the mail room (Kafka) is
  LISTEN_PORT: "8080"                    # The door this service listens on
  NOTIFICATION_SINK: db                  # Save notifications into the database
  KAFKA_CONSUMER_CONCURRENCY: "10"       # Read messages with up to 10 workers
  KAFKA_LOG_LEVEL: WARN                  # Only log Kafka warnings and errors
  LOGGING_FUNCTION_TRACE: "false"        # Don't write detailed step-by-step logs
  LOGGING_FUNCTION_ARG_TRACE: "false"    # Don't log the inputs of each step
  iWALLET_VERSION: overridden-by-overlay # Placeholder; the stable / canary overlay replaces it with the real version
  JAVA_TOOL_OPTIONS: -XX:MaxRAMPercentage=70   # Let the Java program use 70% of its memory allowance
```

Every value is copied from your original `.env`, except the database/Kafka addresses (made longer,
because those live on a different floor) and the last line (added by us).

### 10. `customerMgmt/k3s/service.yaml` — its phone number

```yaml
apiVersion: v1
kind: Service                            # A fixed phone number
metadata:
  name: customermgmt-service             # Number's name; the gateway dials this name
  labels:
    app.kubernetes.io/name: customermgmt-service
spec:
  type: ClusterIP                        # Only reachable from inside the cluster
  selector:
    app.kubernetes.io/name: customermgmt-service   # Forward calls to pods with this note
  ports:
    - name: http                         # Port's name
      port: 8080                         # Callers dial 8080
      targetPort: http                   # Forwarded to the pod's door called "http"
```

### 11. `customerMgmt/k3s/deployment.yaml` — runs Customer Management

```yaml
apiVersion: apps/v1
kind: Deployment                         # Manager: "keep N copies of this service running"
metadata:
  name: customermgmt-service
  labels:
    app.kubernetes.io/name: customermgmt-service
    app.kubernetes.io/part-of: iwallet
spec:
  replicas: 1                            # One copy
  selector:
    matchLabels:
      app.kubernetes.io/name: customermgmt-service   # My pods carry this note
  template:                              # Blueprint of each pod
    metadata:
      labels:
        app.kubernetes.io/name: customermgmt-service
        app.kubernetes.io/part-of: iwallet
    spec:
      terminationGracePeriodSeconds: 60  # 60 seconds to shut down politely
      securityContext:                   # Safety rules for the pod:
        runAsNonRoot: true               #   refuse to run as the all-powerful user
        runAsUser: 1000                  #   run as user 1000
        runAsGroup: 1000                 #   group 1000
        fsGroup: 1000                    #   attached folders are owned by group 1000
      containers:
        - name: customermgmt             # The program inside
          image: ewallet/customermgmt    # Recipe name (the VERSION is added by the stable / canary overlay)
          imagePullPolicy: IfNotPresent  # Download a version from our registry only if this computer does not have it yet
          ports:
            - name: http                 # Name the door
              containerPort: 8080        # It listens on 8080
          envFrom:                       # Hand it all settings from these sources:
            - configMapRef:
                name: customermgmt-config           # the notice board (file 9)
            - secretRef:
                name: customermgmt-db-credentials   # the locked safe with its database user and password
          volumeMounts:
            - name: logs
              mountPath: /app/logs       # a scratch folder where the program writes its log file
          startupProbe:                  # "Finished starting?" knock on door 8080
            tcpSocket:
              port: http
            periodSeconds: 5             #   every 5 s
            failureThreshold: 60         #   for up to 5 minutes
          readinessProbe:                # "Ready for visitors?"
            tcpSocket:
              port: http
            periodSeconds: 10
            timeoutSeconds: 3
          livenessProbe:                 # "Still alive?" — restart if it fails 6 times in a row
            tcpSocket:
              port: http
            periodSeconds: 20
            timeoutSeconds: 3
            failureThreshold: 6
          lifecycle:
            preStop:                     # Just before stopping:
              exec:
                command: ["sleep", "10"] #   wait 10 s so the phone number stops forwarding calls here first (no dropped requests)
          securityContext:
            allowPrivilegeEscalation: false   # no gaining extra powers
            capabilities:
              drop: ["ALL"]              # give up special system powers
          resources:
            requests:
              cpu: 250m                  # reserved: a quarter of a processor core
              memory: 768Mi              # reserved: 768 MB
            limits:
              memory: 1536Mi             # maximum: 1.5 GB
      volumes:
        - name: logs
          emptyDir: {}                   # A temporary folder for logs (disappears when the pod is replaced)
```

Note: the probes only check "is the door open?" because the application has no "health" page.

### 12. `customerMgmt/k3s/kustomization.yaml` — packing list

```yaml
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization                      # Packing list
resources:                               # Include these files:
  - configmap.yaml                       #   settings notice board
  - service.yaml                         #   phone number
  - deployment.yaml                      #   the service itself
secretGenerator:                         # Build a locked safe:
  - name: customermgmt-db-credentials    #   named this
    envs:
      - db-credentials.env               #   from this private file (database user + password)
generatorOptions:
  disableNameSuffixHash: true            # Keep the names simple
```

### 13–16. Program Management (`programMngrMgmt/k3s/`)

`configmap.yaml`, `service.yaml`, `deployment.yaml`, `kustomization.yaml` are **copies of files 9–12**
with only these differences:

| Line | Customer Management | Program Management |
|---|---|---|
| Names / sticky notes | `customermgmt-...` | `programmngr-...` |
| Image | `ewallet/customermgmt` | `ewallet/programmngr-mgmt` |
| Database in `DB_URL` | `.../customerMgmt` | `.../programMngrMgmt` |
| Safe | `customermgmt-db-credentials` | `programmngr-db-credentials` |

---

### 17. `apigateway/k3s/service.yaml` — the gateway's phone number

```yaml
apiVersion: v1
kind: Service
metadata:
  name: api-gateway                      # Name; the entrance guard sends visitors here
  labels:
    app.kubernetes.io/name: api-gateway
spec:
  type: ClusterIP                        # Inside the cluster only
  selector:
    app.kubernetes.io/name: api-gateway  # Forward to the gateway pod
  ports:
    - name: https                        # This port speaks HTTPS (encrypted)
      port: 8080                         # Callers dial 8080
      targetPort: https                  # Forwarded to the pod's "https" door
```

### 18. `apigateway/k3s/serverstransport.yaml` — "how the guard talks to the gateway"

```yaml
apiVersion: traefik.io/v1alpha1          # Edition of the form from Traefik (the entrance guard's tool)
kind: ServersTransport                   # Connection rules between the guard and a server
metadata:
  name: api-gateway                      # Rule set name
spec:
  insecureSkipVerify: true               # Do not check the gateway's certificate name. Safe here because the connection never leaves the computer, and the certificate is made for a different website name.
```

### 19. `apigateway/k3s/middleware.yaml` — adds the "STABLE / CANARY" label to responses

```yaml
apiVersion: traefik.io/v1alpha1          # Traefik's edition
kind: Middleware                         # A small step applied to every response on the way out
metadata:
  name: environment-headers              # Its name
spec:
  headers:                               # It edits response headers (invisible info attached to each reply)
    customResponseHeaders:               #   add these two headers:
      X-Iwallet-Environment: overridden-by-overlay   #   which copy answered (the stable / canary overlay fills it in)
      X-Iwallet-Release: overridden-by-overlay       #   which version (overlay fills it in)
```

This is for the demonstration only. It is used on the test address (8081), so anyone can see that a
reply came from the canary, without changing the application. The main address (8080) mixes both
copies, so it carries no such label; the real split is counted from the entrance guard's diary
instead (see file 28).

### 20. `apigateway/k3s/deployment.yaml` — runs the gateway

```yaml
apiVersion: apps/v1
kind: Deployment                         # Keep the gateway running
metadata:
  name: api-gateway
  labels:
    app.kubernetes.io/name: api-gateway
    app.kubernetes.io/part-of: iwallet
spec:
  replicas: 1                            # One copy
  selector:
    matchLabels:
      app.kubernetes.io/name: api-gateway
  template:
    metadata:
      labels:
        app.kubernetes.io/name: api-gateway
        app.kubernetes.io/part-of: iwallet
    spec:
      terminationGracePeriodSeconds: 45  # 45 seconds to stop politely
      securityContext:                   # Safety rules:
        runAsNonRoot: true               #   not the all-powerful user
        runAsUser: 1000
        runAsGroup: 1000
      containers:
        - name: krakend                  # The gateway program is called KrakenD
          image: krakend:2.10.2          # Recipe: KrakenD 2.10.2 (same as your compose file)
          imagePullPolicy: IfNotPresent
          args: ["krakend", "run", "-d", "-c", "/etc/krakend/krakend.json"]  # Start command: run KrakenD in debug mode using this route list
          ports:
            - name: https
              containerPort: 8080        # Listens on 8080 (HTTPS)
          volumeMounts:
            - name: config
              mountPath: /etc/krakend/krakend.json   # Place the route list here...
              subPath: krakend.json                  # ...as a single file
              readOnly: true
            - name: certificates
              mountPath: /etc/krakend/certificates   # Place the HTTPS certificate + key here
              readOnly: true
          startupProbe:                  # "Finished starting?" Ask the gateway's own health page
            httpGet:
              path: /__health            #   the page
              port: https
              scheme: HTTPS              #   asked over HTTPS
            periodSeconds: 3
            failureThreshold: 40         #   up to 2 minutes
          readinessProbe:                # "Ready?"
            httpGet:
              path: /__health
              port: https
              scheme: HTTPS
            periodSeconds: 10
            timeoutSeconds: 3
          livenessProbe:                 # "Alive?" — restart if it fails 6 times in a row
            httpGet:
              path: /__health
              port: https
              scheme: HTTPS
            periodSeconds: 20
            timeoutSeconds: 3
            failureThreshold: 6
          lifecycle:
            preStop:
              exec:
                command: ["sleep", "10"] # Wait 10 s before stopping so no request is lost
          securityContext:
            allowPrivilegeEscalation: false
            capabilities:
              drop: ["ALL"]
          resources:
            requests:
              cpu: 100m                  # reserved: a tenth of a core
              memory: 128Mi              # reserved: 128 MB
            limits:
              memory: 512Mi              # maximum: 512 MB
      volumes:
        - name: config
          configMap:
            name: api-gateway-config     # The route list comes from this notice board
        - name: certificates
          secret:
            secretName: api-gateway-tls  # The certificate and private key come from this locked safe
```

### 21. `apigateway/k3s/kustomization.yaml` — packing list for the gateway

```yaml
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization
resources:                               # Include:
  - service.yaml                         #   phone number
  - serverstransport.yaml                #   how the guard talks to it
  - middleware.yaml                      #   the STABLE/CANARY label step
  - deployment.yaml                      #   the gateway itself
configMapGenerator:                      # Build a notice board:
  - name: api-gateway-config             #   named this
    files:
      - krakend.json=config/krakend.json #   containing the 503-route list file
secretGenerator:                         # Build a locked safe:
  - name: api-gateway-tls                #   named this
    files:
      - cert.pem=certificates/cert.pem                 # the public certificate
      - private_key.pem=certificates/private_key.pem   # the secret key (kept out of git)
generatorOptions:
  disableNameSuffixHash: true            # Keep names simple
```

---

### 22. `iwallet-k3s/applications/base/kustomization.yaml` — "the full application"

```yaml
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization
resources:                               # The application is these three packing lists, each in its own service folder:
  - ../../../customerMgmt/k3s
  - ../../../programMngrMgmt/k3s
  - ../../../apigateway/k3s
```

### 23. `iwallet-k3s/applications/overlays/stable/kustomization.yaml` — turns the master into the STABLE copy

This is the "photocopy and change a few words" step.

```yaml
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization
namespace: iwallet-stable                # Put the whole copy on the stable floor
resources:
  - ../../base                           # Start from the master copy (file 22)
labels:                                  # Add a sticky note to everything:
  - pairs:
      iwallet.io/track: stable           #   "this is the stable copy"
    includeSelectors: false              #   but don't change how pods are found (that would break things)
    includeTemplates: true               #   do stick it on the pods
images:                                  # Which VERSION of each service to run, and where to fetch it:
  - name: ewallet/customermgmt           #   Customer Management...
    newName: localhost:5000/ewallet/customermgmt   # ...taken from our own registry (the warehouse)...
    newTag: hydrogen-v1.6.0              #   ...version 1.6.0
  - name: ewallet/programmngr-mgmt       #   Program Management...
    newName: localhost:5000/ewallet/programmngr-mgmt
    newTag: hydrogen-v1.6.0              #   ...version 1.6.0
patches:                                 # Small edits:
  - target: {kind: ConfigMap, name: customermgmt-config}   #   in Customer Management's notice board,
    patch: |-
      - {op: replace, path: /data/iWALLET_VERSION, value: hydrogen-v1.6.0}   #   write the version number
  - target: {kind: ConfigMap, name: programmngr-config}    #   same for Program Management
    patch: |-
      - {op: replace, path: /data/iWALLET_VERSION, value: hydrogen-v1.6.0}
  - target: {kind: Middleware, name: environment-headers}  #   in the label step (file 19):
    patch: |-
      - {op: replace, path: /spec/headers/customResponseHeaders/X-Iwallet-Environment, value: STABLE}      # set the label to STABLE
      - {op: replace, path: /spec/headers/customResponseHeaders/X-Iwallet-Release, value: hydrogen-v1.6.0} # and the version
```

`overlays/canary/kustomization.yaml` is identical except: `iwallet-canary`, `canary`, `CANARY`, and the
version numbers, which are whatever the last build wrote there.

**The version lines are written by the assembly line, not by hand.** When Jenkins builds a new version it
rewrites exactly three kinds of lines in the overlay of the floor that gets the build: the `newTag`,
the two `iWALLET_VERSION` values and the `X-Iwallet-Release` label. The other overlay is not touched, and
neither are the service folders (files 9 to 21), which name the image without any version. The edit is
made in the folder on this computer and is not saved back to Git.

Which overlay gets the build depends on the dial (file 32): the canary overlay while the canary has 0% of
the visitors, the stable overlay while the canary has 100%. The floor that serves visitors is never
overwritten, so it keeps the previous version and rolling back is just turning the dial.

---

### 24. `policies/network-policies/infra-db.yaml` — security doors on the infra floor

Two rules in one file, separated by `---`.

```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy                      # A security-door rule
metadata:
  name: default-deny-ingress             # "Close the door to everyone"
  namespace: iwallet-infra               # on the infra floor
spec:
  podSelector: {}                        # applies to ALL pods on the floor
  policyTypes: [Ingress]                 # rule is about who may come IN
---
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: allow-postgres-from-applications # "...except these visitors"
  namespace: iwallet-infra
spec:
  podSelector:
    matchLabels:
      app.kubernetes.io/name: db         # applies only to the database
  policyTypes: [Ingress]
  ingress:
    - from:
        - namespaceSelector:             # visitors may come from floors...
            matchExpressions:
              - key: kubernetes.io/metadata.name
                operator: In
                values: [iwallet-stable, iwallet-canary]   # ...the stable and canary floors only
      ports:
        - protocol: TCP
          port: 5432                     # and only through the database door
```

### 25. `policies/network-policies/infra-kafka.yaml` — the same idea for Kafka

```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: allow-kafka-from-applications    # Who may visit Kafka
  namespace: iwallet-infra
spec:
  podSelector:
    matchLabels:
      app.kubernetes.io/name: broker     # applies to Kafka only
  policyTypes: [Ingress]
  ingress:
    - from:
        - namespaceSelector:
            matchExpressions:
              - key: kubernetes.io/metadata.name
                operator: In
                values: [iwallet-stable, iwallet-canary, iwallet-infra]  # stable, canary and the infra floor itself (Kafka talks to itself)
      ports:
        - protocol: TCP
          port: 9092                     # only through Kafka's door
```

### 26. `policies/network-policies/stable.yaml` — security doors on the stable floor

Three rules. `canary.yaml` is identical with `iwallet-canary`.

```yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: default-deny-ingress             # Rule 1: close the door to everyone
  namespace: iwallet-stable
spec:
  podSelector: {}                        # every pod on the stable floor
  policyTypes: [Ingress]
---
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: allow-same-namespace             # Rule 2: but let pods on the SAME floor talk to each other
  namespace: iwallet-stable
spec:
  podSelector: {}
  policyTypes: [Ingress]
  ingress:
    - from:
        - podSelector: {}                # anyone from this same floor
---
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: allow-traefik-to-api-gateway     # Rule 3: let the entrance guard reach the gateway
  namespace: iwallet-stable
spec:
  podSelector:
    matchLabels:
      app.kubernetes.io/name: api-gateway  # only the gateway
  policyTypes: [Ingress]
  ingress:
    - from:
        - namespaceSelector:
            matchLabels:
              kubernetes.io/metadata.name: kube-system   # visitors from the system floor...
          podSelector:
            matchLabels:
              app.kubernetes.io/name: traefik            # ...that are the Traefik entrance guard
      ports:
        - protocol: TCP
          port: 8080                     # through the gateway's door
```

The effect: stable pods cannot be reached from the canary floor (and the other way round), which keeps
the two copies independent. Rule 3 exists on both floors, so the entrance guard can reach the
gateway of each copy.

### 27. `policies/network-policies/kustomization.yaml` — packing list

```yaml
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization
resources:                               # Install all the door rules:
  - infra-db.yaml
  - infra-kafka.yaml
  - stable.yaml
  - canary.yaml
```

---

### 28. `routing/traefik-entrypoints.yaml` — opens two entrances and lets the splitter see both floors

```yaml
# (comments in the real file explain the same thing)
apiVersion: helm.cattle.io/v1            # Form edition used by K3s's built-in installer helper
kind: HelmChartConfig                    # "Adjust the settings of something K3s installed for us"
metadata:
  name: traefik                          # The thing to adjust: Traefik (the entrance guard)
  namespace: kube-system                 # It lives on the system floor
spec:
  valuesContent: |-                      # The new settings (written as a text block):
    ports:
      primary:                           # Create an entrance named "primary" (the main address)
        port: 8100                       #   inside the guard's building it is door 8100
        protocol: TCP
        expose:
          default: false                 #   do NOT open it to the outside network
        http:
          tls:
            enabled: true                #   use HTTPS (encrypted) with the guard's own temporary certificate
      preview:                           # Create a second entrance named "preview" (the canary test address)
        port: 8101                       #   door 8101
        protocol: TCP
        expose:
          default: false                 #   not opened to the outside network
        http:
          tls:
            enabled: true                #   HTTPS as well
    providers:                           # Settings about how the guard reads its signposts
      kubernetesCRD:                     #   the special signposts we use (IngressRoute, TraefikService)
        allowCrossNamespace: true        #   LET a signpost on one floor point at a gateway on ANOTHER floor
    additionalArguments:                 # Extra switches for the guard:
      - "--accesslog=true"               #   keep a diary of every visitor that comes through...
      - "--accesslog.format=json"        #   ...written in a tidy, machine-readable form
```

We reach the two entrances from our computer through `127.0.0.1:8080` (primary) and
`127.0.0.1:8081` (preview).

Two of these settings need a plain-words explanation:

- **`allowCrossNamespace: true`** — K3s normally forbids a signpost on one floor from pointing at a
  shop on another floor. The traffic splitter (file 29) must point at the gateway on the stable floor
  **and** the gateway on the canary floor, so we switch that rule off. This **loosens one isolation
  rule for the whole mall**: any signpost may now point at a shop on any floor. That is acceptable
  for a one-person demo but is something to review before real use.
- **The access log (the "diary")** — there is no monitoring system in this demo. The diary records
  every request with the floor that answered and whether it succeeded, so we can count how many
  visitors reached the stable copy and the canary, and how many got an error. Read it with
  `kubectl -n kube-system logs deploy/traefik`.

### 29. `routing/primary/base/traefikservice.yaml` — the traffic splitter

This is the heart of the canary idea: a **traffic light that sends, for example, 1 car in 10 down
the new road** and the other 9 down the old road.

```yaml
apiVersion: traefik.io/v1alpha1          # Traefik's own edition of the form
kind: TraefikService                     # A "smart destination" that can share visitors between several places
metadata:
  name: api-gateway-weighted             # Its name: "the weighted gateway"
spec:
  weighted:                              # Share visitors out by weight (like a ratio)
    services:                            # The places that receive visitors:
      - name: api-gateway                #   Place 1: the gateway called "api-gateway"...
        namespace: iwallet-stable        #   ...on the STABLE floor
        port: https                      #   through its HTTPS door
        scheme: https                    #   speak HTTPS to it
        serversTransport: api-gateway    #   using the connection rules from file 18
        weight: 100                      #   its share: 100 parts (in this base file; the folders in file 32 change it)
      - name: api-gateway                #   Place 2: the gateway called "api-gateway"...
        namespace: iwallet-canary        #   ...on the CANARY floor (this is why cross-floor pointing had to be allowed)
        port: https
        scheme: https
        serversTransport: api-gateway
        weight: 0                        #   its share: 0 parts, so nobody is sent there yet
```

A weight is a share, not a percentage by itself. With weights 90 and 10 the guard sends 9 of every
10 visitors to the first place and 1 of every 10 to the second.

### 30. `routing/primary/base/ingressroute.yaml` — "everyone at the main entrance goes to the splitter"

```yaml
apiVersion: traefik.io/v1alpha1
kind: IngressRoute                       # A signpost for the entrance guard
metadata:
  name: api-gateway-primary              # Its name: the signpost for the main address
  labels:
    app.kubernetes.io/name: api-gateway
spec:
  entryPoints:
    - primary                            # This signpost stands at the "primary" entrance (the main address, 8080)
  routes:
    - match: PathPrefix(`/`)             # Every address (everything that starts with "/")...
      kind: Rule
      services:
        - name: api-gateway-weighted     # ...goes to the splitter from file 29
          kind: TraefikService           #   (it is a splitter, not a single shop)
```

There is deliberately **no label step here**. One signpost serves both copies, so a label such as
"STABLE" would be wrong for part of the replies.

### 31. `routing/primary/base/kustomization.yaml`

```yaml
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization
namespace: iwallet-stable                # Put the splitter and its signpost on the stable floor
resources:
  - traefikservice.yaml                  # the splitter (file 29)
  - ingressroute.yaml                    # the signpost (file 30)
```

### 32. `routing/primary/canary-0`, `canary-10`, `canary-25`, `canary-50`, `canary-100` — the dial

Twelve tiny folders (`canary-0`, `-10`, `-20`, `-25`, `-30` ... `-90`, `-100`), each with one `kustomization.yaml`.
The table below shows five of them. They copy the base (files 29–31) and change
only the two weights. `routing/primary/canary-10/kustomization.yaml` is:

```yaml
# Traffic split on the main URL: stable 90%, canary 10%.   (comment line)
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization
resources:
  - ../base                              # Copy the splitter and signpost (files 29-31)
patches:                                 # Edit two numbers:
  - target: {kind: TraefikService, name: api-gateway-weighted}
    patch: |-
      - {op: replace, path: /spec/weighted/services/0/weight, value: 90}   # stable share = 90
      - {op: replace, path: /spec/weighted/services/1/weight, value: 10}   # canary share = 10
```

The folders differ only in those two numbers. `canary-NN` means **NN% of the visitors go to the canary**:

| Folder | Stable share | Canary share | What it means |
|---|---|---|---|
| `canary-0` | 100 | 0 | Nobody reaches the canary (the normal resting state, and the rollback) |
| `canary-10` | 90 | 10 | 1 visitor in 10 tries the new version |
| `canary-25` | 75 | 25 | 1 in 4 |
| `canary-50` | 50 | 50 | Half and half |
| `canary-100` | 0 | 100 | Everybody uses the new version |

**Changing the split is one command**, for example
`kubectl apply -k iwallet-k3s/routing/primary/canary-25`. The main address does not change; only the
ratio behind it does.

**The dial works in both directions.** After the canary reaches 100%, the assembly line puts the next
build on the stable floor (which now has nobody). To bring visitors to it, turn the dial the other way:
`canary-90` gives the stable floor 1 visitor in 10, `canary-80` gives it 2 in 10, and so on down to
`canary-0`. There is no "copy the new version across" step any more.

**Rolling back** at any point: apply the folder that sends everybody to the floor that was serving them,
`canary-0` (stable) or `canary-100` (canary). That floor was never changed, so it still runs the
previous version.

### 33. `routing/canary-direct/ingressroute.yaml` — the test address that always reaches the canary

```yaml
apiVersion: traefik.io/v1alpha1
kind: IngressRoute                       # Another signpost
metadata:
  name: api-gateway-canary-direct        # Its name: "straight to the canary"
  namespace: iwallet-canary              # It stands on the canary floor
  labels:
    app.kubernetes.io/name: api-gateway
spec:
  entryPoints:
    - preview                            # At the "preview" entrance (the test address, 8081)
  routes:
    - match: PathPrefix(`/`)             # Every address...
      kind: Rule
      middlewares:
        - name: environment-headers      # ...first add the STABLE/CANARY label (file 19; it says CANARY here)...
      services:
        - name: api-gateway              # ...then send it to the gateway on this (canary) floor
          port: https                    #   through its HTTPS door
          scheme: https                  #   speak HTTPS to it
          serversTransport: api-gateway  #   using the connection rules from file 18
```

Use `https://127.0.0.1:8081` to test the new version **before** it gets any real visitors. Every
reply on this address carries the label `X-Iwallet-Environment: CANARY`.

### 34. `routing/canary-direct/kustomization.yaml`

```yaml
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization
resources:
  - ingressroute.yaml                    # the signpost above
```

### 33b. `routing/stable-direct/ingressroute.yaml` — the test address for the stable floor

The test address (8081) normally reaches the canary. When the assembly line has put a new build on the
**stable** floor (while nobody uses it), we need a way to try that build too, without using the dial.

```yaml
apiVersion: traefik.io/v1alpha1
kind: IngressRoute                       # Another signpost
metadata:
  name: api-gateway-stable-direct        # "straight to the stable floor"
  namespace: iwallet-stable              # It stands on the stable floor
spec:
  entryPoints:
    - preview                            # At the same test entrance (8081)
  routes:
    - match: PathPrefix(`/`) && Header(`X-Iwallet-Target`, `stable`)   # Only visitors who carry the note "X-Iwallet-Target: stable"
      kind: Rule
      priority: 1000                     # This signpost wins over the canary one when both fit
      middlewares:
        - name: environment-headers      # Add the STABLE/CANARY label (it says STABLE on this floor)
      services:
        - name: api-gateway              # Send the visitor to the gateway on this (stable) floor
          port: https
          scheme: https
          serversTransport: api-gateway
```

Without the note, the test address still goes to the canary exactly as before. Try it with
`curl -k -H 'X-Iwallet-Target: stable' https://127.0.0.1:8081/__health`. The label shows the **name of the
floor** (`STABLE`), not whether that floor is the one visitors use right now.

### 34b. `routing/stable-direct/kustomization.yaml`

Same shape as file 34: it lists `ingressroute.yaml`.

The Blue/Green approach used earlier (two copies and a switch that moved all visitors at once) has
been replaced by the files above, so there is no longer any "switch" folder.

---

## Part 4b — The assembly line files (not YAML, but they decide what the YAML says)

| File | In plain words |
|---|---|
| `Jenkinsfile` | The robot's to-do list. Every ~2 minutes: check the `main` branch; if something changed in the Customer Management or Program Management folders (or the shared `common` folder), build that service. A "first run" has nothing to compare with, so it builds nothing unless the box "build all" is ticked. |
| `ci/pipeline/pick-target.sh`, `build-image.sh`, `push-image.sh`, `set-image-tag.sh`, `deploy.sh`, `wait-started.sh`, `next-steps.sh` | The robot's hands, **one script per job**, so that if something goes wrong you can tell which job failed and run just that one again. (1) Look at the dial and choose the floor with no visitors, or refuse if both floors have visitors; (2) build the program and pack it into a box labelled `version-commit`; (3) put the box in the warehouse; (4) write the new label into that floor's overlay (file 23); (5) tell Kubernetes to apply the overlay, after checking once more that the floor is still empty; (6) wait until the program says "Started"; (7) print what to do next. None of them touches the dial. |
| `ci/pipeline/build-and-push.sh`, `ci/pipeline/lib.sh` | `build-and-push.sh` only runs the seven jobs above in order, for doing it by hand. `lib.sh` is the shared notepad of settings that all of them read (it does no job itself). |
| `ci/registry/registry.sh` | Starts and checks the warehouse (a small Docker program called a registry) on this computer, reachable only from this computer. Knows nothing about iWallet. |
| `ci/jenkins/Dockerfile`, `ci/jenkins/run.sh` | Build and start the robot itself, inside Docker, on `127.0.0.1:9090`. It is given the right to use Docker and `kubectl`, which means it can do anything on this machine: keep its door closed. |
| `ci/setup.sh`, `ci/config.env` | One command that checks what is needed, starts the warehouse and the robot; the ports and names are in the small settings file. |

How a stable-floor build is tried: see file 33b. How a visitor share moves to it: file 32.

## Part 5 — The whole picture in one paragraph

Namespaces make three floors. On the infra floor, the database and Kafka run with storage that
keeps its files, and each has a phone number (Service). On the stable and canary floors, three
services run in each (the gateway, Customer Management, Program Management); each reads its
settings from a notice board (ConfigMap) and its passwords from a locked safe (Secret), and each
is checked with regular "are you OK?" knocks (probes). The stable floor runs the version everyone
uses; the canary floor runs the new version. Security doors (NetworkPolicies) stop the two floors
from entering each other and let only them reach the database and Kafka. The entrance guard
(Traefik) has two entrances, `primary` and `preview`, each protected with HTTPS. The `primary`
entrance leads to a traffic splitter (TraefikService) that sends, say, 9 of every 10 visitors to the
stable floor and 1 to the canary; the `preview` entrance leads only to the canary, for testing.
Turning the dial is one command that changes two numbers, and setting the canary share back to zero
is the rollback. The guard keeps a diary of every visit so we can see how each copy is doing.
Kustomize files only pack all of this together, and make the stable and canary copies from the same master.
Finally, an assembly line (Jenkins) turns every saved change into a labelled image in a local warehouse and installs
it on whichever floor has no visitors, leaving the dial, and therefore the decision to release, to a person.
