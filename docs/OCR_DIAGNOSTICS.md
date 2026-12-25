# Local OCR diagnostics format 1

Settings → OCR Diagnostics provides swipeable overview, history, performance, errors and retailer/brand views. Tab clicks and horizontal swipes use the same Compose Pager state. One shared transparent bottom Save/Share host applies to the full history or selected scans, independent of the displayed tab. Lists extend behind it, with measured end padding and focus clearance. Overview emphasizes the scan count; individual scans open a native bottom sheet with optional text/runtime disclosure. It is completely local. No analytics service, telemetry, upload worker or network transmission is added. AI Playground uses the retained LocalAiLab route and records separate EXPERIMENT attempts. Additive optional AI fields retain artifact/runtime/backend, prompt profile, measured stages and bounded raw output without changing diary Room or the format-1 envelope. Sanitized exports omit experimental prompts and raw responses; no photograph is attached automatically. See [LOCAL_AI_LAB.md](LOCAL_AI_LAB.md).

## Capture and interpretation

Every package-recognition attempt has a UUID and wall-clock timestamp, app version, Android release/device model (no sensitive device ID), model/runtime provenance, normalized upright image dimensions and outcome. Existing Paddle metrics supply initialization, detection and recognition times; monotonic instrumentation measures parsing and total time. Unfinished stages are null, never estimated. Region count and finite line-confidence mean/min/max are descriptive model output, not nutrition accuracy.

Outcomes distinguish running, success, partial extraction, failure, cancellation and process interruption. A queued start marker is updated under the same UUID. On process restart an unfinished marker becomes interrupted; its unmeasured total is unavailable. Android 11+ historical process-exit information supplies a `PROCESS_EXIT_REASON:<Android reason code>` when available. Package AI checkpoints record the worker PID, artifact/profile/backend and stage before JNI. On worker death, available Android exit reason, signal/status and PSS/RSS are retained; these are historical process samples, not peak model RAM. On API 31+ an available native tombstone is copied privately, bounded to 512 KiB. Absence of a trace is explicit, never inferred as absence of a crash. Native Java linkage failures are recorded as recoverable `OCR_RUNTIME_LINKAGE_FAILURE:<exception type>` instead of terminating the review flow. Timing aggregates exclude running/interrupted markers. Missing/ambiguous fields and recognition/parser error categories remain explicit. Failure messages are restricted to safe categories; native exceptions and paths are not logged to production Logcat. Timing aggregates include labelled attempt sample counts; cancelled/failed scans are distinguishable in history. Slowest scans are independently inspectable.

Explicitly changed editor fields are compared to the OCR prefill after a successful diary save, using normalized decimal comparisons. An unchanged field is not verified ground truth. Missing-field completion differs from an explicit correction; amount eaten is a user portion adjustment, never counted as evidence of extraction error. Net-weight diagnostic correction and optional retailer/brand annotations do not modify diary records.

New scans populate automatic brand groups from explicit brand labels in Russian or English. Users can still add a brand or retailer annotation. Unknown remains Unknown. Brand-group counts and correction frequencies are descriptive; small samples cannot establish model accuracy.

## Privacy and retention

Detailed local diagnostics are enabled for all future scans by default, including upgrades where the former detailed setting was disabled. They retain bounded OCR text, parsed fields, product/brand and later corrections. There is no basic/detailed switch or consent dialog. Production package/meal scans retain a normalized JPEG diagnostic copy by default, re-encoded without original EXIF/location metadata before recognition. Source URIs/paths and external originals are not retained. A copy may fail or be evicted; it is not a lossless recognition benchmark fixture. Previously captured basic records remain basic; their missing details cannot be reconstructed. The format-1 field `detailedConsent` is retained for compatibility and identifies records with detailed capture; it no longer represents a user-selected setting.

The diagnostics database resides in noBackupFilesDir, separate from diary Room and isolated from diary failures. Serial asynchronous writes preserve attempt/correction order. Clear invalidates in-flight attempts. Records expire after 30 days with at most 500 scans and an 8 MiB serialized-payload budget, pruned on initialization, writes and periodically while the process is active. The budget bounds payload rather than promising an exact SQLite file size. A separate private attachment store holds at most 64 MiB across scan photos and native traces, for at most the same 30 days. Each photo is bounded to 6 MiB; native traces to 512 KiB. Old/orphaned attachments are evicted independently of text history. Clear removes both records and attachments and invalidates pending capture; legacy rows cannot acquire photos retroactively.

## ZIP reports

Save uses SAF CreateDocument. Share invokes Android Sharesheet through a private cache FileProvider with temporary read permissions. Both require explicit report preview. Choose all scans or selected scans. Consumer report exports include retained full OCR text, product/brand names, parsed nutrition and correction values by default, without an inclusion checkbox. Historical basic scans remain missing these details. Structured records exclude sensitive device IDs/private paths. Saved photos and native traces are excluded unless the user checks the report attachment option (off by default); native traces can contain private paths/technical identifiers and carry an explicit warning. Only attachments for exported detailed scans are included, with stable scan-ID filenames and actual attachment counts. Missing/evicted files are skipped. Up to five extra Photo Picker originals can still be selected explicitly; those originals may contain EXIF/location metadata and have no inferred scan association.

Archive members:

- `summary.json`: schemaVersion 1, creation timestamp, sample counts, outcome/timing summary, model/runtime information and content flags.
- `scans.jsonl`: one structured scan per line, stable session ID, stages/status/confidence/missing/error/correction-field data.
- `corrections.json`: session-linked correction records, including recorded values in consumer reports.
- `README.txt`: units, null semantics, privacy and interpretation limitations.
- `photos/scan-ID.jpg`: retained normalized photo, only when saved attachments are explicitly included.
- `native/scan-ID.pb`: available bounded Android native tombstone protobuf, under the same explicit option.
- `photos/selected-N.image`: extra explicitly picked originals, when requested.

Reports expire from private cache after 24 hours on subsequent report generation. Exported external files are controlled by the user. Clear history does not delete previously saved external reports. No report is uploaded automatically.
## OnePlus 12 report, December 2026

The supplied local export contains 38 finished package scans on Android 16/17
across Just Cal 0.24.0–0.25.1. All reached the OCR result. The elapsed median
was 2,940 ms and p95 was 15,381 ms. Median detection, line recognition and
parsing were 474 ms, 1,932 ms and 15 ms respectively. The three recorded
Gemma worker deaths took 11.45–15.96 s overall and retained the OCR result.
Two tombstones show SIGABRT in nativeCreateConversation with an unresolved
boolean method. Both used GPU, but the missing JNI method has a direct
minification explanation. The third attempt has no retained tombstone.

The report records 30 name edits, 11 consumed-amount edits and 6/3/3/6 edits
for energy/protein/fat/carbs. It also labels 14 scans with missing or uncertain
fields and six with parser/basis issues. These observations identify review
friction. The export has no independent ground truth for full accuracy or the
weight actually eaten. Source photos and raw diagnostic data stay local.

This follow-up preserves LiteRT-LM JNI lookups in release builds. Package
parsing distinguishes compact per-100-g headers from serving weights and
filters common disclaimers from product titles. New diagnostic brand groups
use explicitly labeled brands. Previously stored groups and manual brand
overrides remain available. OCR normalization uses precomputed per-channel
values. See [Package OCR](PACKAGE_OCR.md) and [AI Models](LOCAL_AI_LAB.md).

On OnePlus 7T/API 30, the minified OCR probe read the 3000×4000 rendered
label and the debug Gemma worker passed cancellation and retry on GPU with
the installed artifact. The saved-response macro admission replay passed.
The minified APK mapping preserves LiteRT-LM configuration getters including
getEnableThinking. Full minified Gemma inference on OnePlus 12 remains a
separate device check.

An ARM64 API 37 emulator ran the 23 retained normalized photos with 0.25.0
and the 0.25.2 OCR changes. Both runs completed all 23 and returned identical
numeric prefills, including blanks. Median line recognition was 6,003 → 5,454
ms and median total OCR was 6,996 → 6,265 ms. This was one paired set on an
emulator with uncontrolled host load. The timing does not establish a speedup
on OnePlus 12. Reviewing changed titles surfaced an allergen line, which led
to the final title filter and explicit culinary-name fallback. The follow-up
run recovered the declared dish name on that label.

### Follow-up on the 30 edited names

The editor recorded 15 direct corrections, 11 history substitutions,
three catalog substitutions and one completion of a blank. Those actions
describe how the user changed a value. Comparing the OCR text with the
edited name gives the following primary causes. Some edits have secondary
causes, so the counts use one primary category per edit.

| Primary cause | Count | Observed pattern |
| --- | ---: | --- |
| OCR transcription or omission | 6 | Glued words, substituted letters, or a missing title word |
| Title selection | 13 | Readable title fragments lost, repeated description included, or a standalone callout selected |
| Parsing or display cleanup | 10 | Split declared names, prefixed category text, quotes or terminal punctuation |
| AI-caused name errors | 0 | This package assistance profile writes suggestions for missing macros only |
| Intentional naming | 1 | User reduced a longer printed dish description to a shorter diary name |

The 14 history/catalog substitutions illustrate the value of the existing
explicit Smart Food Matching action. Substitutions can express a local
naming convention, so they remain separate from label ground truth. Matching
continues to require an explicit choice.

On the 23 photos retained by the export, a paired API 37 ARM64 emulator run
completed 23/23 images with both 0.25.2 and 0.25.3. Twenty of those photos
had an edited name in the export. Exact agreement with the edited name
rose from 3/20 to 9/20 after normalizing case, ё, quotes and punctuation
while preserving word boundaries. This measures agreement with the diary
edit, including deliberate naming and saved-food substitutions. It is not
an independent title-accuracy estimate. Blank suggested titles fell from
two to one across the 23 photos. In particular, explicit multiline names
recovered missing side dishes and stopped at printed weight markers. Glued
OCR words, absent title words and partial titles still occur.

The paired runs produced the same numeric editor values on all 23 photos.
Both supplied 19 values for each of energy, protein, fat and carbs, and
15 package weights. The unchanged values have no independent annotation in
this export. Median OCR init / detection / recognition / total on this
emulator were 111 / 707 / 6,693 / 8,593 ms and 105 / 621 / 4,950 / 5,766 ms.
These are sequential runs under changing host load, with no speed claim for
OnePlus 12.

On the 23 rerun photos, the current OCR produced no case with both a
per-100-g basis and a blank macro. The admitted hybrid would therefore
return exactly the OCR prefills. This is a replay of the current
eligibility decision from saved OCR results, with no new model calls on
these photos. The original export's worker failures came from earlier
scans and preprocessing. See [the independent macro evidence](LOCAL_AI_LAB.md#oneplus-7t-follow-up-model-comparison).
