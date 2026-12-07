# VeriAuto

## Setup

Run all the commands from the VeriAuto folder.

**1. Start PostgreSQL**

```bash
source ./scripts/startPostgreSQL.sh
```

**2. Create the database** (first time only)

```bash
source ./scripts/createPostgreDB.sh
```

**3. Build the tables and load the sample data**

```bash
./scripts/setupDB.sh
```

## Running the Application

Run all the commands from the VeriAuto folder.

```bash
./java/compile.sh
```
