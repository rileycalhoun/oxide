# Graph Report - oxide  (2026-12-24)

## Corpus Check
- 49 files · ~106,046 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .blood 34, (none) 3, .frag 2)
- WARNING: 43 of 92 files seen (47%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 971 nodes · 2330 edges · 49 communities (34 shown, 15 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 72 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `cfe9f722`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Writing Blood
- MainActivity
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
- TerminalInputConnection
- vulkan_android_test.c
- VKAPI_CALL
- JNIEnv
- stub_CmdCopyBufferToImage
- VkAllocationCallbacks
- A11yNode
- vulkan_android_test.c
- stub_MapMemory
- Building and packaging
- Terminal slice 1
- stub_CmdPipelineBarrier
- Security and crypto/TLS
- vulkan_text_android.c
- VENDORED.md
- stub_CreateShaderModule
- BloodVkTextVk
- BloodAndroidTextQuad
- DisplayMetrics
- Blood
- Diagnostic examples, CLI refusals and runtime traps
- ImeCursor
- jni.h
- stub_UpdateDescriptorSets
- stub_CreateGraphicsPipelines
- stub_CreateImageView
- stub_CreateDescriptorSetLayout
- Runnable

## God Nodes (most connected - your core abstractions)
1. `JNIEnv` - 50 edges
2. `MainActivity` - 47 edges
3. `BloodAndroidRenderer` - 39 edges
4. `blood_android_unpin()` - 38 edges
5. `BloodVkText` - 29 edges
6. `BloodAndroidTextAtlas` - 27 edges
7. `blood_vk_present()` - 24 edges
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

## Communities (49 total, 15 thin omitted)

### Community 0 - "Writing Blood"
Cohesion: 0.12
Nodes (16): A file, a namespace, a definition, Closures, Control flow, Derives, traits, patterns, Etiquette, Failures, Live today, Numbers, operators, lengths (+8 more)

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
Nodes (88): ANativeWindow, ANativeActivity_onCreate(), blood_android_base_character(), blood_android_borrow_insert(), blood_android_borrow_lookup_pinned(), blood_android_borrow_purge_host(), blood_android_borrow_remove(), blood_android_can_sync_keyboard() (+80 more)

### Community 6 - "vulkan_android.c"
Cohesion: 0.05
Nodes (73): AndroidImages, BloodAndroidRenderer, android_image_bytes(), android_image_put(), android_image_release(), blood_android_vulkan_renderer_ops(), blood_android_vulkan_set_jvm(), blood_vk_create() (+65 more)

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
Nodes (47): atlas_font_metrics(), atlas_get_or_insert(), blood_android_text_atlas_clear(), blood_android_text_atlas_create(), blood_android_text_atlas_destroy(), blood_android_text_atlas_generation(), blood_android_text_atlas_pixels(), blood_android_text_atlas_set_scale() (+39 more)

### Community 16 - "pty.c"
Cohesion: 0.08
Nodes (36): blood_pty_reap(), blood_pty_resize(), blood_pty_signal(), blood_pty_spawn(), blood_pty_test_pgrp_set_probe(), blood_pty_try_wait(), build_env(), darwin_session_member_pgrp() (+28 more)

### Community 17 - "BloodVkText"
Cohesion: 0.13
Nodes (18): blood_android_text_atlas_color(), blood_vk_text_bind(), blood_vk_text_font_metrics(), blood_vk_text_measure(), blood_vk_text_set_fonts(), blood_vk_text_set_scale(), blood_vk_text_bind(), blood_vk_text_commit_submit() (+10 more)

### Community 18 - "stdint"
Cohesion: 0.17
Nodes (6): BloodAndroidFonts, BloodAndroidFonts, UiA11yNode, UiDisplayMetrics, UiImeCursor, UiLiveEventFn

### Community 20 - "vulkan_android_test.c"
Cohesion: 0.11
Nodes (21): blood_android_text_atlas_shape(), blood_vk_text_commit_submit(), blood_vk_text_create(), blood_vk_text_destroy(), blood_vk_text_prepare(), blood_vk_text_rebuild_pipeline(), blood_vk_text_record_upload(), f4_eq() (+13 more)

### Community 21 - "VKAPI_CALL"
Cohesion: 0.13
Nodes (12): stub_AllocateDescriptorSets(), stub_BeginCommandBuffer(), stub_CmdBeginRenderPass(), stub_CmdBindDescriptorSets(), stub_CmdBindPipeline(), stub_CmdBindVertexBuffers(), stub_CmdDraw(), stub_CmdEndRenderPass() (+4 more)

### Community 22 - "JNIEnv"
Cohesion: 0.05
Nodes (93): blood_android_font_asset(), blood_android_fonts_close(), JavaVM, jboolean, jclass, jint, jmethodID, JNIEnv (+85 more)

### Community 23 - "stub_CmdCopyBufferToImage"
Cohesion: 0.22
Nodes (5): find_buf(), stub_CmdCopyBufferToImage(), stub_CreateBuffer(), stub_DestroyBuffer(), stub_GetBufferMemoryRequirements()

### Community 24 - "VkAllocationCallbacks"
Cohesion: 0.14
Nodes (9): stub_CreateDescriptorPool(), stub_CreatePipelineLayout(), stub_CreateRenderPass(), stub_CreateSampler(), stub_DestroyDescriptorPool(), stub_DestroyDevice(), stub_DestroyPipelineLayout(), stub_DestroyRenderPass() (+1 more)

### Community 25 - "A11yNode"
Cohesion: 0.11
Nodes (18): blood_ui_a11y_update(), A11yNode, flags, h, id, label_at, label_len, pad (+10 more)

### Community 26 - "vulkan_android_test.c"
Cohesion: 0.12
Nodes (8): fake_ExceptionClear(), stub_AcquireNextImageKHR(), stub_DeviceWaitIdle(), stub_QueuePresentKHR(), stub_QueueSubmit(), stub_ResetCommandPool(), stub_ResetFences(), stub_WaitForFences()

### Community 27 - "stub_MapMemory"
Cohesion: 0.19
Nodes (10): find_mem(), stub_AllocateMemory(), stub_BindBufferMemory(), stub_BindImageMemory(), stub_CreateImage(), stub_DestroyImage(), stub_FreeMemory(), stub_GetImageMemoryRequirements() (+2 more)

### Community 28 - "Building and packaging"
Cohesion: 0.29
Nodes (7): Android APK, Build the CLI, Building and packaging, Linux desktop developer run, macOS app, Prerequisites, Test

### Community 29 - "Terminal slice 1"
Cohesion: 0.29
Nodes (6): Android mobile controls, Configuration, Implemented behavior, Keyboard defaults, Terminal slice 1, Upstream Blood gaps recorded for this slice

### Community 31 - "Security and crypto/TLS"
Cohesion: 0.40
Nodes (4): Audited-binding path, Blood cryptography and TLS, Current slice, Security and crypto/TLS

### Community 33 - "vulkan_text_android.c"
Cohesion: 0.18
Nodes (11): blood_vk_text_create(), blood_vk_text_rebuild_pipeline(), vt_allocate_set(), vt_create_atlas_gpu(), vt_create_descriptors_and_layout(), vt_create_sampler(), vt_dispatch_complete(), vt_find_memory_type() (+3 more)

### Community 37 - "BloodVkTextVk"
Cohesion: 0.19
Nodes (8): make_vk(), blood_vk_text_destroy(), BloodVkTextVk, device, mem_props, vt_destroy_buf(), vt_destroy_plane(), vt_ensure_buf()

### Community 38 - "BloodAndroidTextQuad"
Cohesion: 0.18
Nodes (11): BloodAndroidTextQuad, band, clip, clip_radii, color, colored, fade_clip_y, fade_y (+3 more)

### Community 39 - "DisplayMetrics"
Cohesion: 0.22
Nodes (9): blood_f32x4, DisplayMetrics, aux_top_left_w, aux_top_right_w, flags, frame, safe_insets, scale (+1 more)

### Community 40 - "Blood"
Cohesion: 0.17
Nodes (12): main(), A project, Already Exists, Blood, Everyday `std` signatures, Install, Naming, Ownership (+4 more)

### Community 41 - "Diagnostic examples, CLI refusals and runtime traps"
Cohesion: 0.20
Nodes (6): Checker diagnostics, Diagnostic examples, CLI refusals and runtime traps, Other omissions, Runtime traps, Silent-clone defaults & ownership traps, Visibility, sweeps & scanner traps

### Community 42 - "ImeCursor"
Cohesion: 0.22
Nodes (9): ImeCursor, active, h, pad, sel_end, sel_start, w, x (+1 more)

### Community 43 - "jni.h"
Cohesion: 0.13
Nodes (11): BloodAndroidFonts, BloodAndroidRendererOps, blood_android_bootstrap_vulkan(), blood_android_set_renderer_ops(), _JavaVM, functions, _jmethodID, _JNIEnv (+3 more)

## Knowledge Gaps
- **62 isolated node(s):** `band`, `clip`, `clip_radii`, `color`, `colored` (+57 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 304 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **15 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ANativeWindow` connect `native_activity.c` to `AGENTS.md — Oxide`, `vulkan_android.c`, `jni.h`?**
  _High betweenness centrality (0.104) - this node is a cross-community bridge._
- **What connects `band`, `clip`, `clip_radii` to the rest of the system?**
  _62 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Writing Blood` be split into smaller, more focused modules?**
  _Cohesion score 0.125 - nodes in this community are weakly interconnected._
- **Why does `AGENTS.md — Oxide` connect `AGENTS.md — Oxide` to `README.md`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `MainActivity` be split into smaller, more focused modules?**
  _Cohesion score 0.13846153846153847 - nodes in this community are weakly interconnected._
- **Why does `TerminalInputView` connect `TerminalInputConnection` to `MainActivity`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Should `steps` be split into smaller, more focused modules?**
  _Cohesion score 0.06439393939393939 - nodes in this community are weakly interconnected._