# Graph Report - oxide  (2026-12-24)

## Corpus Check
- 49 files · ~104,521 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .blood 34, (none) 3, .frag 2)
- WARNING: 43 of 92 files seen (47%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 927 nodes · 2228 edges · 45 communities (35 shown, 10 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 72 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `29e26fd2`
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
- BloodVkText
- stdint
- MainActivity
- vulkan_android_test.c
- VKAPI_CALL
- BloodVkTextFramePrep
- stub_CmdCopyBufferToImage
- VkAllocationCallbacks
- A11yNode
- stub_AcquireNextImageKHR
- stub_MapMemory
- Building and packaging
- Terminal slice 1
- stub_CmdPipelineBarrier
- Security and crypto/TLS
- stub_ResetCommandPool
- ui_clips.h
- VENDORED.md
- stub_CreateShaderModule
- DisplayMetrics
- vulkan_text_android.c
- BloodVkTextVk
- jni.h
- Blood
- Diagnostic examples, CLI refusals and runtime traps
- stub_CreateImageView
- stub_CreateSampler
- stub_UpdateDescriptorSets

## God Nodes (most connected - your core abstractions)
1. `JNIEnv` - 50 edges
2. `BloodAndroidRenderer` - 39 edges
3. `blood_android_unpin()` - 38 edges
4. `BloodVkText` - 29 edges
5. `BloodAndroidTextAtlas` - 27 edges
6. `blood_vk_present()` - 24 edges
7. `blood_android_pin()` - 22 edges
8. `BloodAndroidText` - 21 edges
9. `MainActivity` - 21 edges
10. `jobject` - 20 edges

## Surprising Connections (you probably didn't know these)
- `Android host (Kotlin)` --references--> `ANativeWindow`  [INFERRED]
  AGENTS.md → hosts/android/android/host/android_renderer.h
- `Core invariants` --references--> `ANativeWindow`  [INFERRED]
  AGENTS.md → hosts/android/android/host/android_renderer.h
- `Write Idiomatic Blood (Prefer → Avoid)` --references--> `A11yNode`  [INFERRED]
  .opencode/skills/blood/references/language.md → hosts/android/ui_host_abi_gen.h
- `Blood` --references--> `main()`  [INFERRED]
  .opencode/skills/blood/SKILL.md → hosts/android/android/host/vulkan_android_test.c
- `vt_src_font_metrics()` --calls--> `blood_android_text_font_metrics()`  [INFERRED]
  hosts/android/android/host/vulkan_text_android.c → hosts/android/android/host/text_android.c

## Import Cycles
- None detected.

## Communities (45 total, 10 thin omitted)

### Community 0 - "Writing Blood"
Cohesion: 0.12
Nodes (16): A file, a namespace, a definition, Closures, Control flow, Derives, traits, patterns, Etiquette, Failures, Live today, Numbers, operators, lengths (+8 more)

### Community 1 - "JNIEnv"
Cohesion: 0.05
Nodes (93): blood_android_font_asset(), blood_android_fonts_close(), JavaVM, jboolean, jclass, jint, jmethodID, JNIEnv (+85 more)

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
Nodes (91): ANativeWindow, BloodAndroidRendererOps, blood_android_bootstrap_vulkan(), ANativeActivity_onCreate(), blood_android_base_character(), blood_android_borrow_insert(), blood_android_borrow_lookup_pinned(), blood_android_borrow_purge_host() (+83 more)

### Community 6 - "vulkan_android.c"
Cohesion: 0.05
Nodes (72): AndroidImages, BloodAndroidRenderer, android_image_bytes(), android_image_put(), android_image_release(), blood_android_vulkan_renderer_ops(), blood_android_vulkan_set_jvm(), blood_vk_create() (+64 more)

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
Nodes (50): atlas_font_metrics(), atlas_get_or_insert(), blood_android_text_atlas_clear(), blood_android_text_atlas_color(), blood_android_text_atlas_create(), blood_android_text_atlas_destroy(), blood_android_text_atlas_generation(), blood_android_text_atlas_pixels() (+42 more)

### Community 16 - "pty.c"
Cohesion: 0.08
Nodes (36): blood_pty_reap(), blood_pty_resize(), blood_pty_signal(), blood_pty_spawn(), blood_pty_test_pgrp_set_probe(), blood_pty_try_wait(), build_env(), darwin_session_member_pgrp() (+28 more)

### Community 17 - "BloodVkText"
Cohesion: 0.10
Nodes (22): blood_android_text_set_fonts(), blood_vk_text_bind(), blood_vk_text_font_metrics(), blood_vk_text_measure(), blood_vk_text_set_fonts(), blood_vk_text_set_scale(), blood_vk_text_bind(), blood_vk_text_commit_submit() (+14 more)

### Community 18 - "stdint"
Cohesion: 0.17
Nodes (6): BloodAndroidFonts, BloodAndroidFonts, UiA11yNode, UiDisplayMetrics, UiImeCursor, UiLiveEventFn

### Community 19 - "MainActivity"
Cohesion: 0.08
Nodes (3): MainActivity, TerminalInputView, TerminalInputConnection

### Community 20 - "vulkan_android_test.c"
Cohesion: 0.19
Nodes (14): blood_vk_text_commit_submit(), blood_vk_text_create(), blood_vk_text_destroy(), blood_vk_text_rebuild_pipeline(), blood_vk_text_record_upload(), f4_eq(), fake_vm(), prep_is_zero() (+6 more)

### Community 21 - "VKAPI_CALL"
Cohesion: 0.13
Nodes (13): stub_AllocateDescriptorSets(), stub_BeginCommandBuffer(), stub_CmdBeginRenderPass(), stub_CmdBindDescriptorSets(), stub_CmdBindPipeline(), stub_CmdBindVertexBuffers(), stub_CmdDraw(), stub_CmdEndRenderPass() (+5 more)

### Community 22 - "BloodVkTextFramePrep"
Cohesion: 0.29
Nodes (7): BloodVkTextFramePrep, band_counts, device_lost, has_upload, total_quads, upload_y0, upload_y1

### Community 23 - "stub_CmdCopyBufferToImage"
Cohesion: 0.21
Nodes (6): find_buf(), stub_CmdCopyBufferToImage(), stub_DestroyBuffer(), stub_DestroyImage(), stub_GetBufferMemoryRequirements(), stub_GetImageMemoryRequirements()

### Community 24 - "VkAllocationCallbacks"
Cohesion: 0.11
Nodes (10): stub_CreateBuffer(), stub_CreateDescriptorPool(), stub_CreateDescriptorSetLayout(), stub_CreateGraphicsPipelines(), stub_CreateImage(), stub_CreatePipelineLayout(), stub_DestroyDescriptorPool(), stub_DestroyDescriptorSetLayout() (+2 more)

### Community 25 - "A11yNode"
Cohesion: 0.11
Nodes (18): blood_ui_a11y_update(), A11yNode, flags, h, id, label_at, label_len, pad (+10 more)

### Community 26 - "stub_AcquireNextImageKHR"
Cohesion: 0.17
Nodes (5): stub_AcquireNextImageKHR(), stub_QueuePresentKHR(), stub_QueueSubmit(), stub_ResetFences(), stub_WaitForFences()

### Community 27 - "stub_MapMemory"
Cohesion: 0.24
Nodes (8): find_mem(), stub_AllocateMemory(), stub_BindBufferMemory(), stub_BindImageMemory(), stub_DeviceWaitIdle(), stub_FreeMemory(), stub_MapMemory(), stub_UnmapMemory()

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

### Community 36 - "DisplayMetrics"
Cohesion: 0.10
Nodes (18): blood_f32x4, DisplayMetrics, aux_top_left_w, aux_top_right_w, flags, frame, safe_insets, scale (+10 more)

### Community 37 - "vulkan_text_android.c"
Cohesion: 0.21
Nodes (8): blood_vk_text_create(), blood_vk_text_rebuild_pipeline(), vt_create_atlas_gpu(), vt_create_sampler(), vt_find_memory_type(), vt_note_device_lost(), vt_ok(), vt_src_font_metrics()

### Community 38 - "BloodVkTextVk"
Cohesion: 0.19
Nodes (9): make_vk(), blood_vk_text_destroy(), BloodVkTextVk, device, mem_props, vt_destroy_buf(), vt_destroy_plane(), vt_dispatch_complete() (+1 more)

### Community 39 - "jni.h"
Cohesion: 0.20
Nodes (8): BloodAndroidFonts, _JavaVM, functions, _jmethodID, _JNIEnv, functions, JNIInvokeInterface_, JNINativeInterface_

### Community 40 - "Blood"
Cohesion: 0.17
Nodes (12): main(), A project, Already Exists, Blood, Everyday `std` signatures, Install, Naming, Ownership (+4 more)

### Community 41 - "Diagnostic examples, CLI refusals and runtime traps"
Cohesion: 0.20
Nodes (6): Checker diagnostics, Diagnostic examples, CLI refusals and runtime traps, Other omissions, Runtime traps, Silent-clone defaults & ownership traps, Visibility, sweeps & scanner traps

## Knowledge Gaps
- **62 isolated node(s):** `functions`, `functions`, `width`, `height`, `offset_x` (+57 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 294 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **10 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ANativeWindow` connect `native_activity.c` to `AGENTS.md — Oxide`, `vulkan_android.c`, `jni.h`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **What connects `functions`, `functions`, `width` to the rest of the system?**
  _62 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Writing Blood` be split into smaller, more focused modules?**
  _Cohesion score 0.125 - nodes in this community are weakly interconnected._
- **Why does `AGENTS.md — Oxide` connect `AGENTS.md — Oxide` to `README.md`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Should `JNIEnv` be split into smaller, more focused modules?**
  _Cohesion score 0.05004170141784821 - nodes in this community are weakly interconnected._
- **Why does `A11yNode` connect `A11yNode` to `Writing Blood`, `stdint`?**
  _High betweenness centrality (0.058) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.06439393939393939 - nodes in this community are weakly interconnected._