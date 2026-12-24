# Graph Report - oxide  (2026-12-24)

## Corpus Check
- 49 files · ~104,620 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .blood 34, (none) 3, .frag 2)
- WARNING: 43 of 92 files seen (47%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 934 nodes · 2241 edges · 46 communities (35 shown, 11 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 72 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `5ced4b28`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Writing Blood
- JNIEnv
- AGENTS.md — Oxide
- Oxide
- steps
- native_activity.c
- vulkan_android.c
- _config.yml
- Android host (Kotlin + narrow JNI/C bridge)
- Oxide
- README.md
- Roadmap
- text_atlas_android.c
- pty.c
- vulkan_text_android.c
- stdint
- MainActivity
- vulkan_android_test.c
- VKAPI_CALL
- BloodAndroidText
- stub_CmdCopyBufferToImage
- VkAllocationCallbacks
- A11yNode
- stub_QueueSubmit
- stub_MapMemory
- Building and packaging
- Terminal slice 1
- stub_CmdPipelineBarrier
- Security and crypto/TLS
- stub_ResetCommandPool
- ui_clips.h
- VENDORED.md
- stub_CreateShaderModule
- text_android.c
- JavaVM
- jni_new_string_utf8
- stub_CreatePipelineLayout
- Blood
- Diagnostic examples, CLI refusals and runtime traps
- fake_CallVoidMethod
- font_assets.h
- stub_UpdateDescriptorSets
- stub_CreateGraphicsPipelines

## God Nodes (most connected - your core abstractions)
1. `JNIEnv` - 50 edges
2. `BloodAndroidRenderer` - 39 edges
3. `blood_android_unpin()` - 38 edges
4. `BloodVkText` - 29 edges
5. `BloodAndroidTextAtlas` - 27 edges
6. `blood_vk_present()` - 24 edges
7. `MainActivity` - 23 edges
8. `blood_android_pin()` - 22 edges
9. `BloodAndroidText` - 21 edges
10. `jobject` - 20 edges

## Surprising Connections (you probably didn't know these)
- `Write Idiomatic Blood (Prefer → Avoid)` --references--> `A11yNode`  [INFERRED]
  .opencode/skills/blood/references/language.md → hosts/android/ui_host_abi_gen.h
- `Android host (Kotlin)` --references--> `ANativeWindow`  [INFERRED]
  AGENTS.md → hosts/android/android/host/android_renderer.h
- `Core invariants` --references--> `ANativeWindow`  [INFERRED]
  AGENTS.md → hosts/android/android/host/android_renderer.h
- `Blood` --references--> `main()`  [INFERRED]
  .opencode/skills/blood/SKILL.md → hosts/android/android/host/vulkan_android_test.c
- `vt_src_font_metrics()` --calls--> `blood_android_text_font_metrics()`  [INFERRED]
  hosts/android/android/host/vulkan_text_android.c → hosts/android/android/host/text_android.c

## Import Cycles
- None detected.

## Communities (46 total, 11 thin omitted)

### Community 0 - "Writing Blood"
Cohesion: 0.12
Nodes (16): A file, a namespace, a definition, Closures, Control flow, Derives, traits, patterns, Etiquette, Failures, Live today, Numbers, operators, lengths (+8 more)

### Community 1 - "JNIEnv"
Cohesion: 0.12
Nodes (25): jboolean, jmethodID, JNIEnv, jobject, fake_CallFloatMethod(), fake_CallObjectMethod(), fake_CallStaticObjectMethod(), fake_delete() (+17 more)

### Community 2 - "AGENTS.md — Oxide"
Cohesion: 0.22
Nodes (9): AGENTS.md — Oxide, Android host (Kotlin), Core invariants, Definition of done, Documentation and GitHub Pages, graphify, Orientation, Security and crypto/TLS (+1 more)

### Community 3 - "Oxide"
Cohesion: 0.17
Nodes (12): Building and packaging, Documentation, Oxide, Principles, Relationship with Blood, Repository layout, Roadmap, Security note (+4 more)

### Community 4 - "steps"
Cohesion: 0.06
Nodes (32): if, runs-on, steps, concurrency, cancel-in-progress, group, environment, if (+24 more)

### Community 5 - "native_activity.c"
Cohesion: 0.06
Nodes (89): ANativeWindow, ANativeActivity_onCreate(), blood_android_base_character(), blood_android_borrow_insert(), blood_android_borrow_lookup_pinned(), blood_android_borrow_purge_host(), blood_android_borrow_remove(), blood_android_can_sync_keyboard() (+81 more)

### Community 6 - "vulkan_android.c"
Cohesion: 0.05
Nodes (71): AndroidImages, BloodAndroidRenderer, android_image_bytes(), android_image_put(), android_image_release(), blood_android_vulkan_renderer_ops(), blood_android_vulkan_set_jvm(), blood_vk_create() (+63 more)

### Community 7 - "_config.yml"
Cohesion: 0.25
Nodes (7): baseurl, description, header_pages, markdown, theme, title, url

### Community 9 - "Android host (Kotlin + narrow JNI/C bridge)"
Cohesion: 0.40
Nodes (4): Android host (Kotlin + narrow JNI/C bridge), Boundary, Build, Files

### Community 10 - "Oxide"
Cohesion: 0.50
Nodes (3): Explore, Oxide, Platforms

### Community 11 - "README.md"
Cohesion: 0.29
Nodes (3): Architecture, Implemented layers (slice 1), Principles

### Community 12 - "Roadmap"
Cohesion: 0.40
Nodes (4): Not planned for slice 1, Remaining verification / gaps, Roadmap, Slice 1 verified on this host

### Community 15 - "text_atlas_android.c"
Cohesion: 0.06
Nodes (49): atlas_font_metrics(), atlas_get_or_insert(), blood_android_text_atlas_clear(), blood_android_text_atlas_color(), blood_android_text_atlas_create(), blood_android_text_atlas_destroy(), blood_android_text_atlas_generation(), blood_android_text_atlas_pixels() (+41 more)

### Community 16 - "pty.c"
Cohesion: 0.08
Nodes (36): blood_pty_reap(), blood_pty_resize(), blood_pty_signal(), blood_pty_spawn(), blood_pty_test_pgrp_set_probe(), blood_pty_try_wait(), build_env(), darwin_session_member_pgrp() (+28 more)

### Community 17 - "vulkan_text_android.c"
Cohesion: 0.07
Nodes (40): blood_vk_text_bind(), blood_vk_text_font_metrics(), blood_vk_text_measure(), blood_vk_text_set_fonts(), blood_vk_text_set_scale(), make_vk(), blood_vk_text_bind(), blood_vk_text_commit_submit() (+32 more)

### Community 18 - "stdint"
Cohesion: 0.06
Nodes (35): BloodAndroidFonts, BloodAndroidRendererOps, blood_android_bootstrap_vulkan(), blood_android_set_renderer_ops(), _JavaVM, functions, _jmethodID, _JNIEnv (+27 more)

### Community 19 - "MainActivity"
Cohesion: 0.07
Nodes (3): MainActivity, TerminalInputView, TerminalInputConnection

### Community 20 - "vulkan_android_test.c"
Cohesion: 0.15
Nodes (19): blood_vk_text_commit_submit(), blood_vk_text_create(), blood_vk_text_destroy(), blood_vk_text_rebuild_pipeline(), blood_vk_text_record_upload(), f4_eq(), prep_is_zero(), prep_matches() (+11 more)

### Community 21 - "VKAPI_CALL"
Cohesion: 0.12
Nodes (14): stub_AllocateDescriptorSets(), stub_BeginCommandBuffer(), stub_BindBufferMemory(), stub_BindImageMemory(), stub_CmdBeginRenderPass(), stub_CmdBindDescriptorSets(), stub_CmdBindPipeline(), stub_CmdBindVertexBuffers() (+6 more)

### Community 22 - "BloodAndroidText"
Cohesion: 0.11
Nodes (30): apply_paint(), ascii_eq_ci(), blood_android_text_font_metrics(), blood_android_text_free_bitmap(), blood_android_text_measure(), blood_android_text_rasterize(), BloodAndroidText, BloodAndroidTextBitmap (+22 more)

### Community 23 - "stub_CmdCopyBufferToImage"
Cohesion: 0.15
Nodes (8): find_buf(), stub_CmdCopyBufferToImage(), stub_CreateBuffer(), stub_CreateImage(), stub_DestroyBuffer(), stub_DestroyImage(), stub_GetBufferMemoryRequirements(), stub_GetImageMemoryRequirements()

### Community 24 - "VkAllocationCallbacks"
Cohesion: 0.12
Nodes (10): stub_CreateDescriptorPool(), stub_CreateDescriptorSetLayout(), stub_CreateImageView(), stub_CreateRenderPass(), stub_CreateSampler(), stub_DestroyDescriptorPool(), stub_DestroyDescriptorSetLayout(), stub_DestroyDevice() (+2 more)

### Community 25 - "A11yNode"
Cohesion: 0.12
Nodes (17): A11yNode, flags, h, id, label_at, label_len, pad, parent (+9 more)

### Community 27 - "stub_MapMemory"
Cohesion: 0.17
Nodes (8): find_mem(), stub_AcquireNextImageKHR(), stub_AllocateMemory(), stub_FreeMemory(), stub_MapMemory(), stub_ResetFences(), stub_UnmapMemory(), stub_WaitForFences()

### Community 28 - "Building and packaging"
Cohesion: 0.29
Nodes (7): Android APK, Build the CLI, Building and packaging, Linux desktop developer run, macOS app, Prerequisites, Test

### Community 29 - "Terminal slice 1"
Cohesion: 0.33
Nodes (5): Configuration, Implemented behavior, Keyboard defaults, Terminal slice 1, Upstream Blood gaps recorded for this slice

### Community 31 - "Security and crypto/TLS"
Cohesion: 0.40
Nodes (4): Audited-binding path, Blood cryptography and TLS, Current slice, Security and crypto/TLS

### Community 33 - "ui_clips.h"
Cohesion: 0.11
Nodes (10): strokes_direct(), ui_clip_corner_eff(), ui_clip_intersect_aabb(), ui_icon_band(), ui_image_band_end(), ui_quad_band_end(), ui_stroke_band(), ui_stroke_band_end() (+2 more)

### Community 36 - "text_android.c"
Cohesion: 0.29
Nodes (11): jclass, blood_android_text_set_fonts(), blood_android_typeface(), build_asset(), jni_clear_exc(), jni_fid(), jni_find_class(), jni_mid() (+3 more)

### Community 37 - "JavaVM"
Cohesion: 0.22
Nodes (15): JavaVM, jint, blood_android_text_create(), blood_android_text_destroy(), jni_attach(), jni_attach_raw(), jni_detach(), text_enter() (+7 more)

### Community 38 - "jni_new_string_utf8"
Cohesion: 0.33
Nodes (8): jstring, jni_new_jchar_global(), jni_new_string_utf8(), jni_take_global(), jni_unref_global(), jni_unref_local(), text_init_objects(), utf8_to_utf16()

### Community 39 - "stub_CreatePipelineLayout"
Cohesion: 0.33
Nodes (3): stub_CmdPushConstants(), stub_CreatePipelineLayout(), stub_DestroyPipelineLayout()

### Community 40 - "Blood"
Cohesion: 0.17
Nodes (12): main(), A project, Already Exists, Blood, Everyday `std` signatures, Install, Naming, Ownership (+4 more)

### Community 41 - "Diagnostic examples, CLI refusals and runtime traps"
Cohesion: 0.20
Nodes (6): Checker diagnostics, Diagnostic examples, CLI refusals and runtime traps, Other omissions, Runtime traps, Silent-clone defaults & ownership traps, Visibility, sweeps & scanner traps

### Community 42 - "fake_CallVoidMethod"
Cohesion: 0.70
Nodes (4): fake_CallVoidMethod(), fake_draw_text(), fake_measure(), fake_text_bounds()

## Knowledge Gaps
- **62 isolated node(s):** `advance_dp`, `alpha`, `argb`, `baseline_y`, `height` (+57 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 295 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **11 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ANativeWindow` connect `native_activity.c` to `AGENTS.md — Oxide`, `vulkan_android.c`, `stdint`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **What connects `advance_dp`, `alpha`, `argb` to the rest of the system?**
  _62 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Writing Blood` be split into smaller, more focused modules?**
  _Cohesion score 0.125 - nodes in this community are weakly interconnected._
- **Why does `AGENTS.md — Oxide` connect `AGENTS.md — Oxide` to `README.md`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Should `JNIEnv` be split into smaller, more focused modules?**
  _Cohesion score 0.12473118279569892 - nodes in this community are weakly interconnected._
- **Why does `A11yNode` connect `A11yNode` to `Writing Blood`, `native_activity.c`, `stdint`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.06439393939393939 - nodes in this community are weakly interconnected._