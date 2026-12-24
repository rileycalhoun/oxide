# Graph Report - oxide  (2026-12-24)

## Corpus Check
- 45 files · ~93,179 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .blood 34, (none) 3, .frag 2)
- WARNING: 43 of 88 files seen (49%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 872 nodes · 2017 edges · 36 communities (28 shown, 8 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 43 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f0007b96`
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
- BloodAndroidTextQuad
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
- stub_CreateGraphicsPipelines
- VENDORED.md
- stub_CreateShaderModule

## God Nodes (most connected - your core abstractions)
1. `JNIEnv` - 46 edges
2. `blood_android_unpin()` - 34 edges
3. `BloodAndroidRenderer` - 33 edges
4. `BloodVkText` - 23 edges
5. `blood_android_pin()` - 22 edges
6. `blood_vk_present()` - 22 edges
7. `MainActivity` - 21 edges
8. `BloodAndroidTextAtlas` - 21 edges
9. `A11yNode` - 18 edges
10. `BloodAndroidText` - 18 edges

## Surprising Connections (you probably didn't know these)
- `Android host (Kotlin)` --references--> `ANativeWindow`  [INFERRED]
  AGENTS.md → hosts/android/android/host/android_renderer.h
- `Core invariants` --references--> `ANativeWindow`  [INFERRED]
  AGENTS.md → hosts/android/android/host/android_renderer.h
- `vt_src_font_metrics()` --calls--> `blood_android_text_font_metrics()`  [INFERRED]
  hosts/android/android/host/vulkan_text_android.c → hosts/android/android/host/text_android.c
- `blood_vk_on_activity_create()` --references--> `JavaVM`  [EXTRACTED]
  hosts/android/android/host/vulkan_android.c → hosts/android/android/host/test_stubs/jni.h
- `vk_unpack_quads()` --calls--> `ui_draw_band()`  [INFERRED]
  hosts/android/android/host/vulkan_android.c → hosts/android/ui_clips.h

## Import Cycles
- None detected.

## Communities (36 total, 8 thin omitted)

### Community 0 - "Writing Blood"
Cohesion: 0.05
Nodes (33): Checker diagnostics, A file, a namespace, a definition, Closures, Control flow, Derives, traits, patterns, Etiquette, Failures, Live today (+25 more)

### Community 1 - "JNIEnv"
Cohesion: 0.06
Nodes (85): JavaVM, _JavaVM, functions, jboolean, jclass, jint, jmethodID, _jmethodID (+77 more)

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
Nodes (85): ANativeWindow, ANativeActivity_onCreate(), blood_android_base_character(), blood_android_borrow_insert(), blood_android_borrow_lookup_pinned(), blood_android_borrow_purge_host(), blood_android_borrow_remove(), blood_android_can_sync_keyboard() (+77 more)

### Community 6 - "vulkan_android.c"
Cohesion: 0.06
Nodes (55): BloodAndroidRenderer, blood_android_vulkan_renderer_ops(), blood_android_vulkan_set_jvm(), blood_vk_create(), blood_vk_destroy(), blood_vk_dropped_frames(), blood_vk_f16_to_f32(), blood_vk_font_metrics() (+47 more)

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
Cohesion: 0.05
Nodes (46): atlas_font_metrics(), atlas_get_or_insert(), blood_android_text_atlas_clear(), blood_android_text_atlas_create(), blood_android_text_atlas_destroy(), blood_android_text_atlas_generation(), blood_android_text_atlas_pixels(), blood_android_text_atlas_set_scale() (+38 more)

### Community 16 - "pty.c"
Cohesion: 0.07
Nodes (36): blood_pty_reap(), blood_pty_resize(), blood_pty_signal(), blood_pty_spawn(), blood_pty_test_pgrp_set_probe(), blood_pty_try_wait(), build_env(), darwin_session_member_pgrp() (+28 more)

### Community 17 - "vulkan_text_android.c"
Cohesion: 0.09
Nodes (32): blood_vk_text_bind(), blood_vk_text_font_metrics(), blood_vk_text_measure(), blood_vk_text_set_scale(), make_vk(), blood_vk_text_bind(), blood_vk_text_commit_submit(), blood_vk_text_create() (+24 more)

### Community 18 - "stdint"
Cohesion: 0.07
Nodes (25): BloodAndroidRendererOps, blood_android_bootstrap_vulkan(), blood_android_set_renderer_ops(), blood_f32x4, DisplayMetrics, aux_top_left_w, aux_top_right_w, flags (+17 more)

### Community 19 - "MainActivity"
Cohesion: 0.08
Nodes (3): MainActivity, TerminalInputView, TerminalInputConnection

### Community 20 - "vulkan_android_test.c"
Cohesion: 0.15
Nodes (17): blood_android_text_destroy(), blood_android_text_free_bitmap(), blood_android_text_measure(), blood_vk_text_commit_submit(), blood_vk_text_create(), blood_vk_text_destroy(), blood_vk_text_rebuild_pipeline(), blood_vk_text_record_upload() (+9 more)

### Community 21 - "VKAPI_CALL"
Cohesion: 0.13
Nodes (13): stub_AllocateDescriptorSets(), stub_BeginCommandBuffer(), stub_CmdBeginRenderPass(), stub_CmdBindDescriptorSets(), stub_CmdBindPipeline(), stub_CmdBindVertexBuffers(), stub_CmdDraw(), stub_CmdEndRenderPass() (+5 more)

### Community 22 - "BloodAndroidTextQuad"
Cohesion: 0.09
Nodes (23): BloodAndroidTextQuad, band, clip, clip_radii, color, fade_clip_y, fade_y, overlay (+15 more)

### Community 23 - "stub_CmdCopyBufferToImage"
Cohesion: 0.22
Nodes (5): find_buf(), stub_CmdCopyBufferToImage(), stub_CreateBuffer(), stub_DestroyBuffer(), stub_GetBufferMemoryRequirements()

### Community 24 - "VkAllocationCallbacks"
Cohesion: 0.12
Nodes (10): stub_CreateDescriptorPool(), stub_CreateDescriptorSetLayout(), stub_CreateImageView(), stub_CreatePipelineLayout(), stub_CreateSampler(), stub_DestroyDescriptorPool(), stub_DestroyDescriptorSetLayout(), stub_DestroyDevice() (+2 more)

### Community 25 - "A11yNode"
Cohesion: 0.11
Nodes (18): blood_ui_a11y_update(), A11yNode, flags, h, id, label_at, label_len, pad (+10 more)

### Community 26 - "stub_AcquireNextImageKHR"
Cohesion: 0.17
Nodes (5): stub_AcquireNextImageKHR(), stub_QueuePresentKHR(), stub_QueueSubmit(), stub_ResetFences(), stub_WaitForFences()

### Community 27 - "stub_MapMemory"
Cohesion: 0.18
Nodes (11): find_mem(), stub_AllocateMemory(), stub_BindBufferMemory(), stub_BindImageMemory(), stub_CreateImage(), stub_DestroyImage(), stub_DeviceWaitIdle(), stub_FreeMemory() (+3 more)

### Community 28 - "Building and packaging"
Cohesion: 0.29
Nodes (7): Android APK, Build the CLI, Building and packaging, Linux desktop developer run, macOS app, Prerequisites, Test

### Community 29 - "Terminal slice 1"
Cohesion: 0.33
Nodes (5): Configuration, Implemented behavior, Keyboard defaults, Terminal slice 1, Upstream Blood gaps recorded for this slice

### Community 31 - "Security and crypto/TLS"
Cohesion: 0.40
Nodes (4): Audited-binding path, Blood cryptography and TLS, Current slice, Security and crypto/TLS

## Knowledge Gaps
- **61 isolated node(s):** `functions`, `functions`, `advance_dp`, `alpha`, `baseline_y` (+56 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 291 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **8 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ANativeWindow` connect `native_activity.c` to `AGENTS.md — Oxide`, `vulkan_android.c`, `stdint`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **What connects `functions`, `functions`, `advance_dp` to the rest of the system?**
  _61 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Writing Blood` be split into smaller, more focused modules?**
  _Cohesion score 0.05405405405405406 - nodes in this community are weakly interconnected._
- **Why does `AGENTS.md — Oxide` connect `AGENTS.md — Oxide` to `README.md`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Should `JNIEnv` be split into smaller, more focused modules?**
  _Cohesion score 0.05648625429553265 - nodes in this community are weakly interconnected._
- **Why does `Android host (Kotlin)` connect `AGENTS.md — Oxide` to `native_activity.c`?**
  _High betweenness centrality (0.048) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.06439393939393939 - nodes in this community are weakly interconnected._