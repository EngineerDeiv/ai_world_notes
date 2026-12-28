# Software engineering in Python and Rust

**One project, two implementations.** Build a batch-run analyzer that tells an operator which jobs failed and how often. Start with four synthetic records. Finish with a tested service, a release plan and a recovery drill.

**Verified on 2026-12-27** · English · Markdown checklist for Obsidian

## How to use this roadmap

Start with the first unchecked skill you cannot demonstrate. A passing test and a short explanation are enough to skip familiar material. Work on the same small problem in each language. Check the two languages independently. The order and exercises are a study plan I designed. The references at the end document the concepts and tools.

| Part | Stages | What you can show |
|---|---|---|
| A · Foundations | 01–05 | A parser with predictable behavior |
| B · Data and files | 06–10 | A command-line report that handles messy input |
| C · Program design | 11–15 | A reusable package with tests and interchangeable outputs |
| D · Application engineering | 16–20 | An API, persistent storage and a concurrency test |
| E · Production engineering | 21–25 | A repeatable release, measurements and a recovery exercise |

**Starting contract.** Each line is a job name and either `OK` or `FAIL`, separated by whitespace. Job names have no spaces. Count every failed line, exclude successful jobs from the output and sort by job name. An invalid line stops the report and identifies the one-based line number. Repeated lines represent separate runs until stage 18 introduces run IDs.

```text
load FAIL
sync OK
load FAIL
index FAIL
```

Expected counts are `index = 1` and `load = 2`. The starter lab after stage 25 checks this contract locally.

**Quick reference** · Python `list` and Rust `Vec<T>` both work as growable arrays. Python `dict` and Rust `HashMap<K, V>` support key lookup. For ordered output, sort the Python keys or choose Rust `BTreeMap<K, V>`. [P5, R5]

**Evidence log** · For each completed stage, record the date, the test or commit, and one failure you can now explain. Use only synthetic data.

## A · Foundations

### 01 · Requirements and contracts

A requirement describes a user need. An acceptance test turns that need into observable behavior. Functional requirements describe results. Quality requirements cover properties such as response time and reliability. [S1, S2]

- [ ] **Shared** Write examples for normal, empty, malformed and repeated input. Identify what a batch operator may safely retry.
- [ ] **Python** Write the proposed signature for `count_failures` and document its exceptions.
- [ ] **Rust** Sketch a return type with `Result` and define the information a parse error must preserve.

**Pass** · Both specifications reject an unknown status. A typo must never turn a failure into a success.

### 02 · Variables, types and control flow

A variable binds a name to a value. A type determines which operations make sense. Scope limits where a name is visible. Learn assignment, constants, comparisons, Boolean logic, branching, loops, pattern matching and early returns. [P1, P2, R1]

- [ ] **Python** Use `int`, `float`, `bool`, `str`, `bytes` and `None`. Compare `==` with `is` and check what happens when a name is rebound.
- [ ] **Rust** Use `let`, `mut`, shadowing, `const`, integer widths, floats, `bool`, `char`, tuples, arrays and `Option<T>`.
- [ ] **Both** Implement the status rule with conditionals, then use pattern matching. Compare the fallback cases.

**Pass** · Distinguish zero, missing and invalid counts. Test a negative count before converting it to an unsigned type.

### 03 · Text, binary data and representation

Bytes encode data. Text needs a character encoding. A UTF-8 character can occupy several bytes, and a displayed symbol can contain several Unicode code points. [P1, P3, P16, R2, R3]

- [ ] **Python** Encode `"café"` as UTF-8, decode it, and contrast `len(text)` with `len(encoded)`.
- [ ] **Rust** Compare `String`, `&str`, `&[u8]`, `.len()` and `.chars().count()`. Test a slice boundary with `.get()`.
- [ ] **Both** Explore signed integers, overflow, floating-point rounding, bit masks and byte order with a small binary record.

**Pass** · Explain why the precomposed word `café` has four code points and five UTF-8 bytes. Handle invalid UTF-8 explicitly.

### 04 · Functions, methods and native code

A function encapsulates a calculation. A method is associated with a type or object. A built-in is provided directly by a language environment. Native code is compiled for a target platform. Those labels describe different properties. [P1, P2, P4, R1, R4]

- [ ] **Python** Compare the built-in `len(items)`, the method `line.split()`, a function you define and an imported library function. Practice positional, keyword and default arguments.
- [ ] **Rust** Compare `fn parse(...)`, a method with `&self`, an associated function such as `String::new()` and a macro such as `println!`.
- [ ] **Both** Define parameters, return values, preconditions and side effects. Explain how a native extension or foreign function interface crosses a language boundary.

**Pass** · Parse a line without reading a file or printing. Explain why calling a C routine requires checking its data layout, lifetime and error contract.

### 05 · Memory, ownership and resource lifetime

Aliasing lets multiple names reach the same data. A resource's lifetime determines when it stays usable and when cleanup must happen. Study stack frames, heap allocations, references, smart pointers, reference counting, garbage collection and cleanup. [P1, P3, R1, R16, S4]

- [ ] **Python** Compare aliasing, shallow copies and deep copies of nested lists. Use a context manager to close a file even if parsing raises an exception.
- [ ] **Rust** Predict moves, copies and borrows. Pass a read-only slice and a mutable reference. Explain when `Drop` runs and what a lifetime annotation relates.
- [ ] **Both** Explain mutation and rebinding with examples. Contrast a Python reference with a Rust borrow.

**Pass** · Show a shared-mutation bug in Python and fix it. Explain a rejected Rust borrow and fix it by narrowing the borrow's scope.

## B · Data and files

### 06 · Sequences, stacks and queues

A sequence keeps order. A stack removes the newest item first. A queue removes the oldest first. A priority queue chooses according to a priority rule. [P5, P6, R5, S3]

- [ ] **Python** Use a `list` as a dynamic array and stack, `deque` as a FIFO queue, and `heapq` for priorities. Compare a tuple with a list.
- [ ] **Rust** Compare `[T; N]`, `&[T]`, `Vec<T>`, `VecDeque<T>` and `BinaryHeap<T>`. Use `Reverse` for a minimum-first heap.
- [ ] **Both** Compare array-backed and linked lists for indexing and insertion. Decide which end of the queue workers should read.

**Pass** · Enqueue A, B and C. Demonstrate both FIFO and LIFO. Explain the cost of repeatedly removing the first element of a dynamic array.

### 07 · Maps, sets, trees and graphs

Maps associate keys with values. Sets track membership. Trees represent hierarchy or ordered lookup. A directed graph can represent job dependencies. [P5, P6, R5, S3]

- [ ] **Python** Count failures with `dict` and `Counter`. Use `set` for seen IDs and a dictionary of lists for dependencies.
- [ ] **Rust** Compare `HashMap` and `BTreeMap`. Use the entry API for counts, `HashSet` for membership and adjacency lists for dependencies.
- [ ] **Both** Distinguish a missing key from a zero count. Explain collisions and the difference between insertion order and sorted order.

**Pass** · Shuffle the four records and get the same sorted report. Never deduplicate by job name because the same job may run many times.

### 08 · Algorithms and complexity

An algorithm is a repeatable procedure. Time and space complexity describe how its cost grows. Compare constant, logarithmic, linear, linearithmic and quadratic growth. [S3, R5, P5]

- [ ] **Python** Implement linear search, then use binary search on sorted data. Sort failures with an explicit tie-breaker.
- [ ] **Rust** Use iterators for a linear scan, `binary_search` on a sorted slice and a comparator for ranking.
- [ ] **Both** Practice recursion and iteration, breadth-first and depth-first search, topological sorting, greedy choices and dynamic programming. Detect a dependency cycle.

**Pass** · For n records and k distinct failed jobs, explain why expected hash-based counting plus comparison sorting costs O(n + k log k) under bounded key costs. State the O(k) storage assumption.

### 09 · Files, directories and serialization

Paths locate resources. Streams let a program process input incrementally. Serialization converts structured values to a format another program can read. [P3, P7, R2, R6]

- [ ] **Python** Use `pathlib`, `with`, buffered reads and `tempfile`. Read a log line by line and export one CSV or JSON report.
- [ ] **Rust** Use `Path`, `PathBuf`, `std::fs`, `BufReader` and `BufWriter`. Propagate read, write and flush errors.
- [ ] **Both** In a temporary directory only, create subdirectories, list entries, filter extensions, inspect metadata, copy, rename and remove a disposable fixture. Define policies for permissions, symlinks and missing paths.

**Pass** · Test an empty directory, a missing file and a malformed record. Publish a completed report only after validation. Confirm a failed run leaves the last good report intact.

### 10 · Command-line programs and error handling

A CLI is an interface for people and schedulers. Standard output carries results, standard error carries diagnostics and the exit status signals completion. [P1, P3, R1, R2]

- [ ] **Python** Add arguments, help and explicit exit codes. Catch specific exceptions at the program boundary.
- [ ] **Rust** Parse arguments, use `Option` for absence and `Result` for fallible work. Propagate failures with `?` and report them in `main`.
- [ ] **Both** Read configuration from arguments and environment variables. State precedence. Compare a child process with a shell command and pass arguments separately.

**Pass** · A valid empty log succeeds. A missing file fails with a nonzero status. A malformed line produces a useful error without contaminating the report.

## C · Program design

### 11 · Modules, packages, libraries and dependencies

A module groups related code. A package is a unit of organization or distribution whose exact meaning varies by ecosystem. A library exposes reusable behavior through a public interface. [P1, P8, R1, R7]

- [ ] **Python** Separate parsing, aggregation and CLI modules. Create an isolated environment and describe the distribution in `pyproject.toml`. Distinguish an import package from an installable distribution.
- [ ] **Rust** Separate a library crate and binary target in one package. Practice modules, `pub`, `use`, `Cargo.toml`, features and `Cargo.lock`.
- [ ] **Both** Identify direct and transitive dependencies. Document how to reproduce a clean installation and review a dependency update.

**Pass** · Import or link the parser without starting the CLI. Rebuild from a clean checkout and run the same fixtures.

### 12 · Object-oriented programming and data modeling

Encapsulation protects an object's rules. Polymorphism lets different implementations satisfy one interface. Composition combines behaviors. Inheritance specializes a base class in languages that support it. [S2, P1, P9, R8, R17]

- [ ] **Python** Model a run with a dataclass and an enum. Compare instance methods, class methods, inheritance, composition and a structural `Protocol`.
- [ ] **Rust** Use a struct, enum, private fields and `impl`. Define a `ReportWriter` trait. Compare generic trait bounds with `dyn ReportWriter`.
- [ ] **Both** Reject invalid states during construction. Implement two interchangeable report writers. Use generics to describe data-independent behavior and compare compile-time and runtime dispatch.

**Pass** · Switch writers without changing counting logic. Explain how Rust traits share behavior and why they do not provide class inheritance.

### 13 · Functional programming and iterators

Pure functions depend on their arguments and have no external side effects. Higher-order functions accept or return functions. Lazy iterators defer work until a consumer requests values. [P10, R9]

- [ ] **Python** Practice comprehensions, generators, `yield`, closures, decorators and `map` or `filter`.
- [ ] **Rust** Practice closures, `iter`, `iter_mut`, `into_iter`, `map`, `filter`, `fold` and `collect`.
- [ ] **Both** Keep reading and writing outside the transformation logic. Compare a lazy transformation with a materialized list.

**Pass** · Feed both versions the same iterator once. Prove they report malformed rows instead of silently dropping them.

### 14 · Design principles and patterns

Cohesion keeps related behavior together. Coupling measures dependencies between components. A pattern describes a recurring design problem and a reusable solution with trade-offs. [S2, A1, A2]

- [ ] **Shared** Apply SOLID to one change. Separate responsibilities, extend through a stable interface, preserve behavior when substituting implementations, keep interfaces focused and make business logic depend on abstractions.
- [ ] **Python** Pass a writer function as a Strategy. Wrap an external record format in an Adapter. Use a factory when construction varies.
- [ ] **Rust** Use a closure or trait for Strategy, a wrapper type for Adapter and a constructor for validated creation.
- [ ] **Both** Review duplication, simplicity and speculative abstractions. Compare the cost of a new interface with a plain function.

**Pass** · Support a second input format by changing only its adapter and tests. Remove any abstraction that adds no useful boundary.

### 15 · Testing, debugging and version control

Tests specify behavior. Debugging isolates the cause of a failure. Version control records changes so a fix can be reviewed, repeated or reversed. [S2, P3, P13, R10, G1]

- [ ] **Python** Use `unittest`, setup fixtures, exception assertions and a debugger. Use test doubles for external I/O.
- [ ] **Rust** Use `#[test]`, `assert_eq!`, integration tests and documentation tests. Read compiler diagnostics and a backtrace.
- [ ] **Both** Distinguish unit, integration, contract, end-to-end, regression and load tests. Check a property such as invariance under input reordering.
- [ ] **Git** Practice status, diff, staging, commits, branches, review, merge conflicts, tags, bisect and revert in a disposable repository.

**Pass** · Reproduce a defect with a failing test, fix it in a separate commit and show that reverting the fix reproduces the failure.

## D · Application engineering

### 16 · Networking, APIs and frameworks

An API is a contract a caller uses. A library supplies functionality you invoke. A framework provides an application lifecycle and calls your handlers. A web API adds HTTP semantics and a network boundary. [W1, W2, W3, W4, R11]

- [ ] **Shared** Explain DNS, IP addresses, ports, TCP, TLS, HTTP methods, headers, bodies and status codes. Compare REST, RPC and asynchronous messages.
- [ ] **Python** Use a FastAPI route to validate a request and delegate to the parser. Keep framework objects outside the counting function.
- [ ] **Rust** Use an axum router, extractor, handler and response. Map domain errors to predictable HTTP errors.
- [ ] **Both** Document a JSON schema and sample requests. Add pagination, a version policy and timeouts. Explain where middleware runs.

**Pass** · One client can call either implementation. Test a valid request, invalid input, an unknown resource and a server failure.

### 17 · Databases and persistence

A relational database stores structured rows. Keys identify and connect records. Transactions group changes so partial updates can be rolled back. Indexes speed selected reads at a storage and write cost. [D1, D2, D3, D5]

- [ ] **Shared** Design jobs and runs tables. Practice constraints, normalization, joins, filtering, grouping, indexes, transactions and isolation.
- [ ] **Python** Implement a storage interface. Bind query parameters and use explicit transaction boundaries.
- [ ] **Rust** Implement the same repository contract with typed row conversion and explicit database errors.
- [ ] **Both** Compare query plans before and after adding an index. Test a schema migration on a disposable database.

**Pass** · Query the same counts as the file version. Force a failure halfway through a transaction and verify that no partial run is visible.

### 18 · Architecture and distributed systems

Architecture defines major boundaries, communication and deployment units. A layered application separates responsibilities. A modular monolith deploys modules together. Services and event-driven systems introduce network and delivery failure modes. [A1, A2, A3, A4]

- [ ] **Both** Separate domain rules from the CLI, HTTP and database adapters. Describe dependency direction and compare synchronous calls with queue-based work.
- [ ] **Python** Add a consumer that accepts a unique run ID and processes duplicate deliveries idempotently.
- [ ] **Rust** Implement the same rule. Use a unique database constraint or equivalent atomic protection against concurrent duplicates.
- [ ] **Shared** Compare retries with backoff, circuit breakers, dead-letter queues, caching, invalidation, replication, partitioning and consistency trade-offs.

**Pass** · Deliver one event twice and two separate runs of the same job once each. Count three distinct runs. Explain how a timeout after commit can trigger a duplicate.

### 19 · Operating systems and concurrency

Processes isolate program execution. Threads in a process share memory. Concurrency lets tasks make overlapping progress. Parallelism executes work simultaneously. Async I/O lets a task yield while waiting. [S4, P11, P12, R12, R18]

- [ ] **Python** Compare threads, worker processes and `asyncio`. Identify the interpreter build and workload before making claims about CPU parallelism.
- [ ] **Rust** Compare threads, message channels, `Arc`, `Mutex`, `Send`, `Sync`, futures and `async/await`. Explain the executor's job.
- [ ] **Both** Limit in-flight work. Handle cancellation, timeouts, backpressure, race conditions, deadlocks and orderly shutdown.

**Pass** · A slow reader cannot create an unbounded queue. Concurrent runs match the sequential reference and workers shut down on error.

### 20 · Security and privacy

A trust boundary separates inputs or users with different permissions. Authentication establishes identity. Authorization limits allowed operations. [S5, W2, R6, D1]

- [ ] **Shared** Identify assets, entry points, sensitive fields and abuse cases. Define least-privilege permissions for readers and writers.
- [ ] **Python** Validate request sizes and paths. Keep secrets out of code, fixtures and tracebacks. Avoid executing input as code.
- [ ] **Rust** Validate the same inputs and resource limits. Review unsafe and foreign-code boundaries separately.
- [ ] **Both** Test access control, log redaction and dependency updates. Account for symlinks and changes between a path check and a file operation.

**Pass** · An unauthorized user cannot read another team's report. Oversized input is rejected early. A synthetic secret never appears in application logs.

## E · Production engineering

### 21 · Profiling and performance

A benchmark measures an operation under stated conditions. A profiler identifies where the program spends time or allocates memory. [P3, P14, P15, R7, R15, S3, S6]

- [ ] **Python** Profile parsing and aggregation separately with `cProfile`. Use `tracemalloc` to inspect traced Python allocations.
- [ ] **Rust** Measure an optimized build. Inspect unnecessary cloning, allocation, buffering and data layout.
- [ ] **Both** Compare a fixed input on the same hardware. Record build settings, warm-up, repetitions, throughput, latency percentiles and peak process memory.

**Pass** · Publish the inputs, measurements and output-equivalence tests. Keep Python allocation measurements separate from total process memory.

### 22 · Builds, CI/CD and delivery

A build produces a runnable artifact. Continuous integration checks changes together. Delivery prepares a releasable artifact. Deployment runs that artifact in a target environment. [S1, S6, P8, R7, W5, A5]

- [ ] **Python** Build a wheel, install it in an isolated environment and test the installed package.
- [ ] **Rust** Produce an optimized executable for a specified target and verify its runtime dependencies.
- [ ] **Both** Automate formatting checks, linting, tests, dependency review and packaging. Compare a direct process deployment with a container image.
- [ ] **Shared** Record the source revision and artifact identifier. Promote the same tested artifact, supply configuration separately and document rollback.

**Pass** · A failing test blocks release. An earlier version can read the current data or has a tested migration recovery plan.

### 23 · Reliability, observability and incident response

Metrics summarize behavior, logs record events and traces follow work across components. A service-level indicator measures user-visible behavior. A service-level objective sets its target. [S6, S7, S8, A2, A4]

- [ ] **Python** Emit structured events and measure runtime, failed runs and input freshness.
- [ ] **Rust** Emit the same fields and error categories. Carry a correlation ID across work boundaries.
- [ ] **Both** Define a batch completion objective, an actionable alert, a runbook and a rollback or replay procedure. Keep high-cardinality IDs out of metric labels.

**Pass** · Simulate a missing file and a slow dependency. Detect both, recover without double counting, and explain the impact in a brief incident report.

### 24 · Maintenance, teamwork and engineering judgment

Maintenance keeps behavior correct as requirements change. An architecture decision record preserves the problem, alternatives, decision and consequences. [S1, S2, G1, A3, S6]

- [ ] **Shared** Break a feature into issues with acceptance criteria. Estimate effort and operational cost. Identify privacy, accessibility and licensing concerns.
- [ ] **Python** Deprecate a public function and document its replacement. Add a compatibility test for an existing caller.
- [ ] **Rust** Review an API change for ownership, type and error compatibility. Preserve existing callers during the transition.
- [ ] **Both** Review a small change, refactor under tests, document technical debt and write release notes.

**Pass** · A new contributor can reproduce the build, explain one design decision and restore the previous release using the repository alone.

### 25 · Portfolio delivery

A reproducible comparison shows which design decisions affected correctness, maintainability and performance. [S1, S2, S6]

- [ ] **Python** Publish the reference implementation, fixture generator and test suite.
- [ ] **Rust** Publish the equivalent implementation and demonstrate output parity on the same fixtures.
- [ ] **Both** Include an API contract, a benchmark report, one design decision, a deployment checklist and evidence of one recovery drill.

**Pass** · A reviewer can reproduce the results from a clean checkout using synthetic data. Document any discrepancy, failed check or untested deployment target.

## Starter lab · One contract in two languages

Use a local Bash session. The exercises work with synthetic data and standard libraries only. The Python example creates its own temporary directory. The Rust example places its source file and test executable in a new temporary directory. It prints that directory for later inspection. No network access, package installs or cloud services are needed.

### Python · [P1, P3, P6, P7, P17]

```bash
python3 - <<'PY'
from collections import Counter
from pathlib import Path
from tempfile import TemporaryDirectory

def count_failures(lines):
    failures = Counter()
    for number, line in enumerate(lines, 1):
        parts = line.split()
        if len(parts) != 2 or parts[1] not in {"OK", "FAIL"}:
            raise ValueError(f"Invalid record on line {number}")
        job, status = parts
        if status == "FAIL":
            failures[job] += 1
    return dict(sorted(failures.items()))

with TemporaryDirectory() as folder:
    path = Path(folder) / "jobs.log"
    path.write_text("load FAIL\nsync OK\nload FAIL\nindex FAIL\n", encoding="utf-8")
    with path.open(encoding="utf-8") as stream:
        result = count_failures(stream)
    assert result == {"index": 1, "load": 2}
    assert count_failures([]) == {}
    assert count_failures(["load OK"]) == {}
    try:
        count_failures(["load OK", "broken"])
    except ValueError as error:
        assert "line 2" in str(error)
    else:
        raise AssertionError("Bad input was accepted")
    print(result)
    print("4 checks passed")
PY
```

**Observed result** · CPython 3.12.16 printed `{'index': 1, 'load': 2}` and `4 checks passed`. The Python documentation below covers newer Python 3 releases. The lab uses features available in the tested interpreter.

### Rust · [R2, R5, R10, R13, R14]

This version borrows job names from the input string and returns an ordered map. The caller must keep the input alive while using the map. When you switch to reading one line at a time, try storing owned `String` keys.

```bash
(
  set -eu
  work=$(mktemp -d)
  printf 'Test directory: %s\n' "$work"
  cat > "$work/checks.rs" <<'RS'
use std::collections::BTreeMap;

fn count_failures(input: &str) -> Result<BTreeMap<&str, usize>, usize> {
    let mut counts = BTreeMap::new();
    for (index, line) in input.lines().enumerate() {
        let mut fields = line.split_whitespace();
        match (fields.next(), fields.next(), fields.next()) {
            (Some(job), Some("FAIL"), None) => {
                *counts.entry(job).or_insert(0) += 1;
            }
            (Some(_), Some("OK"), None) => {}
            _ => return Err(index + 1),
        }
    }
    Ok(counts)
}

#[test]
fn mixed() {
    let rows = "load FAIL\nsync OK\nload FAIL\nindex FAIL\n";
    let expected = BTreeMap::from([("index", 1), ("load", 2)]);
    assert_eq!(count_failures(rows), Ok(expected));
}
#[test]
fn empty() { assert_eq!(count_failures(""), Ok(BTreeMap::new())); }
#[test]
fn success() { assert_eq!(count_failures("load OK"), Ok(BTreeMap::new())); }
#[test]
fn invalid() { assert_eq!(count_failures("load OK\nbroken"), Err(2)); }
RS
  rustc --edition=2024 --test "$work/checks.rs" -o "$work/checks"
  "$work/checks"
)
```

**Expected result** · Four tests pass. This example targets a compiler supporting Rust 2024 Edition. The workspace had no Rust compiler, so this result is illustrative.

**Next exercise** · Add a fifth case for `load UNKNOWN` and a sixth for `load OK extra`. Both should fail on line 1. For parity, agree on UTF-8, line endings, whitespace and the permitted job-name alphabet before comparing arbitrary files.

## Tool reference

The licenses below describe the main projects. Bundled code and project dependencies can have their own terms. Deployment entries describe possible execution locations. The exercises use local execution only.

| Tool and role | License | Deployment | Limitation and response |
|---|---|---|---|
| [CPython](https://github.com/python/cpython) · Python interpreter and standard library | Open source · PSF License v2, with additional notices | Local, self-hosted or cloud hosts and containers | Type annotations alone do not enforce input validity. Validate incoming records explicitly. [P9, T1, T9] |
| [Rust and rustc](https://github.com/rust-lang/rust) · compiler and standard library | Open source · primarily MIT and Apache-2.0, with exceptions | Local or CI compiler. Deploy the binary to a compatible OS and architecture. | Borrow checks cannot validate foreign code contracts. Keep native boundaries narrow and test them. [R4, R13, T2] |
| [Cargo](https://github.com/rust-lang/cargo) · package, build and test manager | Open source · primarily MIT and Apache-2.0, with bundled exceptions | Developer workstation and CI build hosts | Debug and release profiles differ. Record the selected profile with performance results. [R7, R15, T3] |
| [Git](https://github.com/git/git) · distributed revision history | Open source · GPL-2.0, with compatible exceptions | Local repository, self-hosted or hosted remotes | Parallel edits may conflict. Review the merge and rerun tests. [G1, T4] |
| [FastAPI](https://github.com/fastapi/fastapi) · Python HTTP framework | Open source · MIT | ASGI application on local, self-hosted or cloud infrastructure | Routes alone do not handle process restarts or TLS. Configure supervision and TLS at deployment. [W3, W5, T5] |
| [axum](https://github.com/tokio-rs/axum) · Rust HTTP router and handlers | Open source · MIT | Library compiled into a service run on a compatible host or container | Missing request extensions can fail at runtime. Prefer typed state for required shared data and test route setup. [W4, T6] |
| [PostgreSQL](https://github.com/postgres/postgres) · relational database server | Open source · PostgreSQL License | Local server, self-hosted server or managed cloud database | Indexes increase write work. Compare real query plans and write costs before adding indexes. [D1–D4, T7, T8] |

## Reference index

All entries are **[OFFICIAL]** project documentation, standards, first-party publications or course materials. Dates refer to the page or edition when supplied. The labels “fecha no indicada” mark pages without a stated publication or update date. A toolchain build date is not treated as the publication date of a page. Documentation links may move to newer versions.

### Software engineering and operations

- **S1** [OFFICIAL] IEEE Computer Society · SWEBOK Guide V4.0 Topics · Software engineering knowledge areas · fecha no indicada · <https://www.computer.org/education/bodies-of-knowledge/software-engineering/topics>
- **S2** [OFFICIAL] MIT 6.005 · Software Construction, Readings · Spring 2016 course · fecha no indicada · <https://ocw.mit.edu/courses/6-005-software-construction-spring-2016/pages/readings/>
- **S3** [OFFICIAL] MIT 6.006 · Introduction to Algorithms · Spring 2020 course · fecha no indicada · <https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-spring-2020/>
- **S4** [OFFICIAL] Operating Systems: Three Easy Pieces · Authors’ edition 1.10 · 2023-11 · <https://pages.cs.wisc.edu/~remzi/OSTEP/>
- **S5** [OFFICIAL] NIST SP 800-218 · Secure Software Development Framework · SSDF 1.1 · 2022-02 · <https://csrc.nist.gov/pubs/sp/800/218/final>
- **S6** [OFFICIAL] Google · Site Reliability Engineering · Book, contents and practices · fecha no indicada · <https://sre.google/sre-book/table-of-contents/>
- **S7** [OFFICIAL] Google · Data Processing Pipelines · SRE, chapter 25 · fecha no indicada · <https://sre.google/sre-book/data-processing-pipelines/>
- **S8** [OFFICIAL] OpenTelemetry · Signals · Telemetry concepts · 2026-03-10 · <https://opentelemetry.io/docs/concepts/signals/>

### Python

- **P1** [OFFICIAL] The Python Tutorial · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/tutorial/index.html>
- **P2** [OFFICIAL] Built-in Functions · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/library/functions.html>
- **P3** [OFFICIAL] The Python Standard Library · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/library/index.html>
- **P4** [OFFICIAL] Extending and Embedding the Python Interpreter · Python 3.15.3 · 2026-12-24 · <https://docs.python.org/3/extending/index.html>
- **P5** [OFFICIAL] Data Structures · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/tutorial/datastructures.html>
- **P6** [OFFICIAL] collections · Container datatypes · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/library/collections.html>
- **P7** [OFFICIAL] pathlib · Object-oriented filesystem paths · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/library/pathlib.html>
- **P8** [OFFICIAL] Packaging Python Projects · PyPA user guide · 2026-12-24 · <https://packaging.python.org/en/latest/tutorials/packaging-projects/>
- **P9** [OFFICIAL] typing · Support for type hints · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/library/typing.html>
- **P10** [OFFICIAL] Functional programming guide · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/howto/functional.html>
- **P11** [OFFICIAL] Concurrent Execution · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/library/concurrency.html>
- **P12** [OFFICIAL] asyncio · Asynchronous I/O · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/library/asyncio.html>
- **P13** [OFFICIAL] unittest · Unit testing framework · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/library/unittest.html>
- **P14** [OFFICIAL] profile · Pure Python profiler · Python 3.15.3, cProfile compatibility · 2026-12-27 · <https://docs.python.org/3/library/profile.html>
- **P15** [OFFICIAL] tracemalloc · Trace memory allocations · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/library/tracemalloc.html>
- **P16** [OFFICIAL] Unicode guide · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/howto/unicode.html>
- **P17** [OFFICIAL] Command line and environment · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/using/cmdline.html>

### Rust

- **R1** [OFFICIAL] The Rust Programming Language · Introduction · Rust Book, 2024 Edition · fecha no indicada · <https://doc.rust-lang.org/stable/book/ch00-00-introduction.html>
- **R2** [OFFICIAL] The Rust Standard Library · Rust std 1.101.0 · fecha no indicada · <https://doc.rust-lang.org/stable/std/index.html>
- **R3** [OFFICIAL] Storing UTF-8 Encoded Text with Strings · Rust Book, 2024 Edition · fecha no indicada · <https://doc.rust-lang.org/stable/book/ch08-02-strings.html>
- **R4** [OFFICIAL] The Rustonomicon · Foreign Function Interface · Rust and C boundaries · fecha no indicada · <https://doc.rust-lang.org/nomicon/ffi.html>
- **R5** [OFFICIAL] std::collections · Rust std 1.101.0 · fecha no indicada · <https://doc.rust-lang.org/stable/std/collections/index.html>
- **R6** [OFFICIAL] std::fs · Rust std 1.101.0 · fecha no indicada · <https://doc.rust-lang.org/stable/std/fs/index.html>
- **R7** [OFFICIAL] Hello, Cargo! · Rust Book, 2024 Edition · fecha no indicada · <https://doc.rust-lang.org/stable/book/ch01-03-hello-cargo.html>
- **R8** [OFFICIAL] Characteristics of Object-Oriented Languages · Rust Book, 2024 Edition · fecha no indicada · <https://doc.rust-lang.org/stable/book/ch18-01-what-is-oo.html>
- **R9** [OFFICIAL] Processing a Series of Items with Iterators · Rust Book, 2024 Edition · fecha no indicada · <https://doc.rust-lang.org/book/ch13-02-iterators.html>
- **R10** [OFFICIAL] How to Write Tests · Rust Book, 2024 Edition · fecha no indicada · <https://doc.rust-lang.org/stable/book/ch11-01-writing-tests.html>
- **R11** [OFFICIAL] Building a Single-Threaded Web Server · Rust Book, 2024 Edition · fecha no indicada · <https://doc.rust-lang.org/stable/book/ch21-01-single-threaded.html>
- **R12** [OFFICIAL] Fearless Concurrency · Rust Book, 2024 Edition · fecha no indicada · <https://doc.rust-lang.org/stable/book/ch16-00-concurrency.html>
- **R13** [OFFICIAL] The rustc book · Tests · Test harness and --test · fecha no indicada · <https://doc.rust-lang.org/rustc/tests/index.html>
- **R14** [OFFICIAL] The rustc book · Command-line Arguments · Edition and executable path · fecha no indicada · <https://doc.rust-lang.org/rustc/command-line-arguments.html>
- **R15** [OFFICIAL] The Cargo Book · Profiles · Build profiles · fecha no indicada · <https://doc.rust-lang.org/cargo/reference/profiles.html>
- **R16** [OFFICIAL] What Is Ownership? · Rust Book, 2024 Edition · fecha no indicada · <https://doc.rust-lang.org/stable/book/ch04-01-what-is-ownership.html>
- **R17** [OFFICIAL] Defining Shared Behavior with Traits · Rust Book, 2024 Edition · fecha no indicada · <https://doc.rust-lang.org/stable/book/ch10-02-traits.html>
- **R18** [OFFICIAL] Fundamentals of Asynchronous Programming · Rust Book, 2024 Edition · fecha no indicada · <https://doc.rust-lang.org/stable/book/ch17-00-async-await.html>

### HTTP and frameworks

- **W1** [OFFICIAL] IETF · RFC 9110, HTTP Semantics · HTTP methods and responses · 2022-06 · <https://www.rfc-editor.org/rfc/rfc9110.html>
- **W2** [OFFICIAL] Microsoft · Web API Design Best Practices · HTTP API design · 2025-05-08 · <https://learn.microsoft.com/en-us/azure/architecture/best-practices/api-design>
- **W3** [OFFICIAL] FastAPI · First Steps · Routes and handlers · fecha no indicada · <https://fastapi.tiangolo.com/tutorial/first-steps/>
- **W4** [OFFICIAL] axum · Crate documentation · axum 0.8.9 · fecha no indicada · <https://docs.rs/axum/latest/axum/>
- **W5** [OFFICIAL] FastAPI · Deployment Concepts · Process management and HTTPS · fecha no indicada · <https://fastapi.tiangolo.com/deployment/concepts/>

### Persistence

- **D1** [OFFICIAL] PostgreSQL · Tutorial · PostgreSQL 19 · fecha no indicada · <https://www.postgresql.org/docs/current/tutorial.html>
- **D2** [OFFICIAL] PostgreSQL · Indexes · PostgreSQL 19 · fecha no indicada · <https://www.postgresql.org/docs/current/indexes.html>
- **D3** [OFFICIAL] PostgreSQL · Concurrency Control · PostgreSQL 19 · fecha no indicada · <https://www.postgresql.org/docs/current/mvcc.html>
- **D4** [OFFICIAL] Google Cloud · Cloud SQL overview · Managed PostgreSQL example · 2026-12-22 · <https://cloud.google.com/sql/docs/postgres/introduction>
- **D5** [OFFICIAL] PostgreSQL · Data Definition · PostgreSQL 19 · fecha no indicada · <https://www.postgresql.org/docs/current/ddl.html>

### Architecture and delivery

- **A1** [OFFICIAL] Microsoft · Architectural Principles · Separation of concerns and dependency inversion · 2023-05-09 · <https://learn.microsoft.com/en-us/dotnet/architecture/modern-web-apps-azure/architectural-principles>
- **A2** [OFFICIAL] Microsoft · Cloud Design Patterns · Architecture pattern catalog · 2026-06-03 · <https://learn.microsoft.com/en-us/azure/architecture/patterns/>
- **A3** [OFFICIAL] Microsoft · Architecture Styles · Styles and trade-offs · 2026-11-04 · <https://learn.microsoft.com/en-us/azure/architecture/guide/architecture-styles/>
- **A4** [OFFICIAL] Microsoft · Retry Pattern · Transient failures and retries · 2026-11-24 · <https://learn.microsoft.com/en-us/azure/architecture/patterns/retry>
- **A5** [OFFICIAL] Docker · What is a container? · Containers and process isolation · fecha no indicada · <https://docs.docker.com/get-started/docker-concepts/the-basics/what-is-a-container/>

### Version control

- **G1** [OFFICIAL] Pro Git · Second edition · 2014 · <https://git-scm.com/book/en/v2>

### Source code and licensing

- **T1** [OFFICIAL] Python · History and License · Python 3.15.3 · 2026-12-27 · <https://docs.python.org/3/license.html>
- **T2** [OFFICIAL] rust-lang/rust · Repository and licensing · fecha no indicada · <https://github.com/rust-lang/rust>
- **T3** [OFFICIAL] rust-lang/cargo · Repository and licensing · fecha no indicada · <https://github.com/rust-lang/cargo>
- **T4** [OFFICIAL] git/git · Official mirror and license · fecha no indicada · <https://github.com/git/git>
- **T5** [OFFICIAL] fastapi/fastapi · Repository and license · fecha no indicada · <https://github.com/fastapi/fastapi>
- **T6** [OFFICIAL] tokio-rs/axum · Repository and license · fecha no indicada · <https://github.com/tokio-rs/axum>
- **T7** [OFFICIAL] PostgreSQL · License · Project license · fecha no indicada · <https://www.postgresql.org/about/licence/>
- **T8** [OFFICIAL] postgres/postgres · Official source mirror · fecha no indicada · <https://github.com/postgres/postgres>
- **T9** [OFFICIAL] python/cpython · Reference implementation · fecha no indicada · <https://github.com/python/cpython>
