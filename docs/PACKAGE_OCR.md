# Offline package-label OCR

Persistent local content diagnostics, measured scan history and structured local reports are described in [OCR_DIAGNOSTICS.md](OCR_DIAGNOSTICS.md). The diagnostic instrumentation does not change model weights, preprocessing or nutrition calculations.

## Production flow and boundary

Scan package → CameraX / Photo Picker → Photo Review → Use photo → local OCR →
deterministic parsing → one editable FoodEditor with contextual saved-food suggestions →
explicit Add to diary.
The selected diary date is retained. No OCR result writes Room automatically.
Repeated submission is guarded by editor busy/completed state. Every field can be
corrected; missing or uncertain values remain empty and normal FoodValidator rules
apply. Net package grams can initialize Amount eaten, with a separate explanation.
New manual amounts start empty; edits retain the saved amount. Empty new manual
names request focus/keyboard once, with saved event state.

Production recognition is coordinated by FoodRecognitionRouter. PP-OCRv5 always
runs first. Explicitly selected Gemma may fill only blank protein/fat/carbohydrate
fields from a reliable nutrition-crop-v2, with OCR and model both referring to
100 g. It preserves OCR energy, title, mass and nonempty macros; model energy,
name and mass are ignored. Failure preserves the baseline after native cleanup.
The separate Paddle transcription task has no production admission. The new
[27-photo comparison and task gate](ai-verification/2026-10-28/README.md) records
82/127 correct OCR editor fields versus 94/127 with twelve correct macro
recoveries, zero wrong accepted values and zero OCR losses in this sample.
Thirty-three visible fields remain empty. This is a narrow task admission, not
full nutrition extraction; other devices/labels require broader evaluation.
AI Models and the separate AI Playground are described in [LOCAL_AI_LAB.md](LOCAL_AI_LAB.md).
Meal assistance is name-only; numerical estimates and photo-derived weight are disabled.
Recognition has no network or Google Play Services dependency and no Python runtime.

## Models, exports and provenance

These are official PaddlePaddle **published ONNX exports**, rather than an
unverified conversion performed locally. The original eslav Paddle configuration
is retained to make preprocessing/dictionary provenance reviewable.

| Asset | Source and pinned revision | Bytes | SHA-256 |
| --- | --- | ---: | --- |
| `ocr/det/inference.onnx` | [PP-OCRv5_mobile_det_onnx](https://huggingface.co/PaddlePaddle/PP-OCRv5_mobile_det_onnx/tree/e6f4fa85f00e168c862bc462aebca69eef9b3d3d) | 4,826,518 | `a431985659dc921974177a95adcfbb90fd9e51989a5e04d70d0b75f597b6e61d` |
| `ocr/eslav/inference.onnx` | [eslav_PP-OCRv5_mobile_rec_onnx](https://huggingface.co/PaddlePaddle/eslav_PP-OCRv5_mobile_rec_onnx/tree/9a32171fc5718746875e1a261818884517975013) | 7,887,627 | `b3018ef2b09a0250b6e0c8e871c927098363e5fd4df890cc68e8358eb0aaf1bd` |

Total model bytes: **12,714,145** (12.13 MiB). Models are bundled in main assets;
there is no runtime download. The dictionaries/configuration come from
[eslav_PP-OCRv5_mobile_rec](https://huggingface.co/PaddlePaddle/eslav_PP-OCRv5_mobile_rec/tree/7553801264d3379d8d2e854971989e5e26c22e03).
`characters.json` preserves the configuration's 517 characters in order, then
appends a space. CTC blank index 0 makes **519 output classes**. The adapter checks
input/output shapes and the dictionary size against the actual ONNX sessions.
The default Android Chinese recognition model is not used for Russian.

The Android geometry/DB postprocessing files under `com/paddle/ocr` come from
[PaddleOCR deploy/ppocr-android](https://github.com/PaddlePaddle/PaddleOCR/tree/dab3fe35379033fdcb2d0e9572fac0b36c9a9ebf/deploy/ppocr-android).
Their copyright/license headers remain; the immutable-local cleanup is marked.
The SDK was inspected against the
[official Android deployment guide](https://www.paddleocr.ai/latest/en/version3.x/inference_deployment/cross_platform/android_deployment.html).
Just Cal uses a small adapter around its postprocessing, avoiding the SDK's
default recognition model/color assumptions and its unrelated demo app.

## Runtime and preprocessing

- ONNX Runtime Android **1.23.2**, CPU; OpenCV Android **4.12.0**.
- Four intra-op CPU threads, one inter-op thread, serialized recognition.
  Session/tensor/result/native Mat lifetimes are explicitly scoped off main.
  CPU arenas are disabled to avoid retained buffers for dynamic line widths.
- Existing ImagePreprocessor applies all EXIF rotation/reflection and sRGB software
  decoding, bounded to 12 MP / 4096 px; content URIs are copied privately.
  Review uses its smaller independent preview budget. Clockwise quarter turns compose
  with the normalized EXIF orientation at decode time. Preview, OCR, nutrition crop,
  model input and diagnostic attachments share the chosen orientation. Rotation
  preserves the private source and survives recreation and visits to AI Models.
- Detection scales to at most 1600 px with dimensions divisible by 32. BGR channels
  are divided by 255 and normalized by ImageNet mean/std in CHW format.
  DB threshold 0.3, box threshold 0.55, unclip 1.5; recognition is bounded to 384 lines.
- Perspective line crops use the original full-budget decoded image, preserving
  small text after detection downsampling. Crops run sequentially rather than
  retaining a bitmap for every region. Recognition height is 48, dynamic width
  up to 3200, minimum padded width 320, normalized padding zero.
- **eslav uses BGR**, as specified in its configuration, with normalization
  `pixel / 127.5 - 1`. The default Android SDK recognizer swaps BGR to RGB;
  that behavior is deliberately not applied to eslav.
- Greedy CTC removes blanks and repeated adjacent indices, preserving repeats
  separated by blanks. Confidence averages emitted character probabilities.
- Detection and recognition use byte lookup tables for channel normalization.
  The tables evaluate the same operations and preserve zero padding.
- Predominantly vertical labels are rotated and detected again; low-confidence
  line crops are also evaluated at 180°. Predominantly inverted recognition
  transforms coordinates before reconstructing paragraph order.
- Cancellation is checked between synchronous native operations. An in-flight
  native call finishes before its resources are closed; no main-thread inference.

Reading order uses box height/vertical proximity and horizontal order. It is a
heuristic for label paragraphs, not a complete document-layout engine.

## Deterministic extraction

NutritionLabelParser uses explicit RU/EN nutrition context and units. It handles
comma/dot decimals, common Latin/Cyrillic homoglyphs, wrapped nutrient labels and
hyphenated Russian words. It distinguishes per 100 g, per serving, ambiguous
tables, net weight and consumed amount. Ingredients, storage/manufacturer/cooking
sections terminate nutrition extraction. Conflicting candidates stay missing.
Compact nutrition headings can retain an explicit 100 g basis. A serving
weighing 100 g is kept as serving data. A longer or decimal mass cannot match
by its numeric suffix. Product disclaimers, allergen lists and generic legal
openings are excluded from title selection. An explicit culinary descriptor
can supply the editable name when the main title is missing or incomplete.
The description may continue onto a nearby, aligned line. Printed weight
markers end the title. A freestanding list of meat types is a callout, while
nearby title lines continue to supply parts of the product name.

If confident OCR macros exceed 101.5 g per 100 g together, the editor leaves
the three macro fields blank. The 1.5 g allowance covers up to 0.5 g of
rounding per field. Raw OCR and parsed evidence are retained. Food matching
treats these values as conflicting and package AI skips macro completion for
that scan. Energy and explicitly read net weight are independent of this guard.

Declared kcal take priority over kJ. kJ-only energy uses exact BigDecimal division
by **4.184**, rounded HALF_UP to two places. No language model performs arithmetic.
Only values with confidence ≥ 0.8 and supported basis fill the editor; header
confidence participates in nutrition confidence. OCR Diagnostics retains raw text,
confidence, stage timings and field provenance.
OCR probability does not prove factual correctness. Product names use title
geometry and, for short categories, the explicit culinary product descriptor.

## Matching handoff

FoodMatchEvidenceAdapter reads the existing PackageScanPrefill and optional routed
RecognitionDraft after recognition. It retains known/missing/uncertain/conflicting and
AI-recovered fields and the original nutrition basis. Unsupported basis is non-comparable,
not contradictory numeric evidence. Only explicit existing metadata is eligible; historical
manufacturer/brand/delivery information is never inferred. OCR net mass remains independent
of consumed amount; VLM package mass is not used for matching or consumed amount.

The adapter performs no OCR/model calls and does not change PP-OCRv5, Gemma admission,
image ownership, native lifecycle or preprocessing. Matching and inline comparison remain
optional in FoodEditor; explicit Save is still the only diary persistence point.
See [architecture](ARCHITECTURE.md#reusable-foods-and-matching).

## Native packaging and licensing

Paddle code/model metadata: Apache-2.0; ONNX Runtime: MIT; OpenCV: Apache-2.0 with
third-party notices. Preserve the included `ocr/licenses` and `ocr/NOTICE.txt`.
The OpenCV SDK/ORT notice collections include optional providers/components and
do not imply every listed component is linked on Android. ITT uses its BSD option.
The actual ARM64 OpenCV build information was inspected on the OnePlus 7T: no
Intel IPP or non-free OpenCV algorithms are enabled. Its linked image libraries,
protobuf, TBB/ITT and ADE are covered by the SDK notices; additional full notices
are retained for libwebp, LLVM libc++, Carotene (NVIDIA BSD-3-Clause), and
[KleidiCV 0.5.0](https://gitlab.arm.com/kleidi/kleidicv/-/tree/f5996f99977c37f738344e027b4751158e4e3a48)
(Arm Apache-2.0), as pinned by the OpenCV 4.12.0 source.

The shipped ABI is **arm64-v8a**: OnePlus 7T/12 and ARM64 emulators. Upstream
OpenCV x86 includes proprietary Intel IPP whose binary-only/no-modification terms
must not be included in this GPL app. x86 emulator support requires an OpenCV
build without IPP plus renewed native licensing/alignment verification.

This software is based in part on the work of the Independent JPEG Group.
See [LICENSING.md](LICENSING.md) for remaining pre-existing app-wide inventory work.


## Verification and reproducible evidence

- [Initial OCR fixtures](ocr-verification/2026-10-11/README.md) retain raw/parsed
  reports for the original three photos. [Optimization evidence](ocr-verification/2026-10-11-optimization/README.md)
  retains the thread/latency/quality comparison behind the current four-thread profile.
  Historical implementation narratives and rejected runtime investigations remain in Git.
- [Twelve-photo review](ai-verification/2026-10-22/quality-audit.md#packages-fresh-12-photo-bundled-ocr-run)
  records 42/54 extracted and 37/54 prefilled numbers, with zero wrong nonempty numeric
  prefills in that sample. The strict complete-extraction assertion still fails;
  it is not weakened or counted as a passing quality gate.
- [Current 27-photo reference/comparison](ai-verification/2026-10-28/README.md) retains
  source hashes, baseline omissions, raw VLM attempts and the narrow Gemma macro gate.
  A safe missing value and a correctly recognized value are different outcomes.

Build/install the debug app and AndroidTest APK with the Wrapper. Place original
case1.jpg/case2.jpg/case3.jpg under the debug app's external ocr-fixtures directory:

```sh
adb shell am instrument -w -r \
  -e class 'com.justcal.app.ocr.PackageOcrDeviceTest#realLabelFixtures' \
  -e realOcrFixtures true \
  com.justcal.app.debug.test/androidx.test.runner.AndroidJUnitRunner
```

Requested missing fixtures fail; absent opt-in flags skip before fixture access.
Reports under ocr-results retain raw/parsed results and measured values. Tests on
rendered synthetic pixels exercise models/rotation, not real-label accuracy.
The twelve/27-photo instructions and other flags are in the linked evidence.

## Minified JNI contract

Keep app/proguard-rules.pro: ONNX Runtime's JNI looks up fixed Java class/member
names; its pinned Android archive does not supply the required consumer rules.
Preserve ai.onnxruntime classes/members and OpenCV CvException's String constructor.
A controlled build without the rules reproduced native SIGABRT on API 30; that
does not prove every historical interrupted scan had the same cause.

The debug-signed, non-debuggable ocrCheck variant exercises actual minified JNI in a
separate package. Its OcrJniProbe returned MINIFIED_OCR_OK on OnePlus 7T/API 30 using
a 3000×4000 rendered RU/EN label. The corrected repeat measured initialization 292 ms,
detection 1495 ms, recognition 955 ms, total 3060 ms. This is a single synthetic run,
not a real-label benchmark or production-signature qualification.
Reproduction: [RELEASING.md](RELEASING.md#local-minified-ocr-verification).

## Limits

Glare, perspective, tiny/curved text, mixed orientations and multi-column tables can
lose detection or reading order. No dense-label tiling/dewarping runtime is bundled.
Serving-only/ambiguous layouts require manual per-100-g input. Names/confidence need
broader calibration; uncertainty remains editable rather than guessed.
Minified real-package recognition, OnePlus 12/Android 16 and production-signed device
execution need separate validation. Native/driver memory-cycle evidence is incomplete.

### December 2026 upstream review

The official PP-OCRv5 mobile detector and eslav ONNX repositories still publish
the exact SHA-256 values of the bundled files.

[PP-OCRv6](https://www.paddleocr.ai/main/en/version3.x/pipeline_usage/OCR.html)
ships newer general detectors and recognizers. Its official recognition set is
Chinese, Japanese, English and Latin-script languages. The
[separate Cyrillic models](https://github.com/metrika-labs/PP-OCRv6_rec_cyrillic)
are candidates for an ONNX/CTC dictionary compatibility check and paired
Russian/English label corpus. The shipped mobile detector and eslav recognizer
retain their pinned weights pending that comparison. A detector change also
requires bounding-box/crop quality checks.

[ONNX Runtime 1.32.0](https://github.com/microsoft/onnxruntime/releases/tag/v1.32.0)
and [OpenCV 4.14/5.x](https://github.com/opencv/opencv/releases) are available.
The Android ORT 1.32.0 ARM64 core is about 36.3 MB versus 19.3 MB in the current
artifact. Keep the qualified OCR runtimes pending a measured package-label
benefit and native packaging/license review. The changes here address app
preprocessing and extraction.

### PP-OCRv6 paired device comparison

The local opt-in batch accepts the [official tiny detector](https://huggingface.co/PaddlePaddle/PP-OCRv6_tiny_det_onnx/tree/2ba1506c0380b8f0b03dd142459aac66d4421f6c)
and [Metrika Labs' tiny Cyrillic recognizer](https://huggingface.co/metrika-labs/PP-OCRv6_tiny_rec_cyrillic_onnx/tree/4c81739cc05ca5e0c03e5718d97030b2c450759e).
Put the pinned ONNX files in the debug external files subdirectory
ocr-v6-fixture as det.onnx and rec.onnx. Serialize the recognizer's
PostProcess.character_dict from inference.yml in order as characters.json
with a final space entry. The existing PackagePhotoBatchDeviceTest selects
the candidate with batchOcrModel=v6-tiny-cyrillic. Use a separate batchRun
from the bundled-model run. Android checks tensor shape and class count
against the dictionary.

On OnePlus 7T/API 30, both pipelines completed six independently reviewed
Russian labels and the public [SPAM Less Sodium photo](https://commons.wikimedia.org/wiki/File:Spam_Can_Nutritional_Label.jpg).
Median init / detection / recognition / total were 236 / 1,164 / 4,273 /
5,855 ms for v5 and 80 / 823 / 1,520 / 2,635 ms for v6. Median post-call app
PSS was 188,274 versus 183,411 KiB. These are sequential runs and post-call
samples. Initialization includes reading v5 assets into the adapter and
opening the v6 files by path, so it includes a loader difference.

| Printed Russian control fields | v5 | v6 |
| --- | ---: | ---: |
| kcal | 5/6 | 5/6 |
| Protein | 4/6 | 4/6 |
| Fat | 4/6 | 3/6 |
| Carbohydrates | 5/6 | 3/6 |
| Net mass | 3/4 | 2/4 |
| Exact visible name | 1/5 | 1/5 |

The v6 run read a visible fat value of 7.6 g as 76 g. On the English photo,
v5 read “Serv.Size 2 oz. (56g)” and “Calories 180”; v6 damaged the serving
line and omitted units in some nutrient rows. Neither supplied numeric
per-100-g prefills. Keep v5 for its stronger field extraction on these labels.
The final macro-total guard keeps the conflicting 76 g reading available
as evidence while suppressing the impossible group in the editor.

The ARM64 API 37 emulator also ran both OCR variants on the SPAM photo and
[Tcoe33's Little Hug label photo](https://commons.wikimedia.org/wiki/File:Nutrition_facts_2014-03-17_08-47.jpg).
Both left per-100-g values blank. Bundled v5 classified Little Hug as
serving-based, and v6 left the basis unknown. Neither recovered a complete
name in these two English back-label photographs. These checks cover
serving safety and runtime compatibility on one English example of each
package, with no English per-100-g accuracy estimate.
