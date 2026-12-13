package com.example.data

object CreativeToolsCatalog {

    val all30SuperTools: List<StudioToolEntry> = listOf(
        // PART 1: 12 ADVANCED AI TOOLS
        StudioToolEntry("tool_01", "1. AI Movie Director", "Concepts, scripts, dialogues, shot lists & storyboards", "Production", "movie_maker", SubscriptionTier.PREMIUM, "Part 1: 12 AI Tools", "Local Plan + Cloud AI Ready"),
        StudioToolEntry("tool_02", "2. Character Memory System", "Consistent faces, rigs, outfits & consent-verified voices", "3D", "character_vault", SubscriptionTier.PREMIUM, "Part 1: 12 AI Tools", "Live Local Vault"),
        StudioToolEntry("tool_03", "3. AI Virtual Camera", "Camera angles, zoom, focus, pan/tilt, lens & DOF presets", "Camera", "tool_workbench:tool_03", SubscriptionTier.PREMIUM, "Part 1: 12 AI Tools", "Live CameraX + Presets"),
        StudioToolEntry("tool_04", "4. AI Scene Builder", "3D environments, lighting, weather & reusable sets", "3D", "threed_studio", SubscriptionTier.PREMIUM, "Part 1: 12 AI Tools", "Interactive 3D Canvas"),
        StudioToolEntry("tool_05", "5. AI Actor Studio", "Expressions, dialogue, TTS voice & consent check", "Production", "tool_workbench:tool_05", SubscriptionTier.PREMIUM, "Part 1: 12 AI Tools", "TTS Active + Video API Pending"),
        StudioToolEntry("tool_06", "6. VFX Studio", "Particles, compositing, chroma key & cinematic transitions", "Editor", "video_editor", SubscriptionTier.PREMIUM, "Part 1: 12 AI Tools", "Local Timeline FX"),
        StudioToolEntry("tool_07", "7. AI Auto Editor", "Highlight pacing, music sync, captions & timeline assembly", "Editor", "video_editor", SubscriptionTier.FREE, "Part 1: 12 AI Tools", "Local Timeline Editor"),
        StudioToolEntry("tool_08", "8. Virtual Production Studio", "Virtual film sets, green screen stage & cast staging", "Production", "movie_maker", SubscriptionTier.PREMIUM, "Part 1: 12 AI Tools", "Live Stage Preview"),
        StudioToolEntry("tool_09", "9. AI Music Composer", "Soundtracks, instrumentals & voiceover audio studio", "Audio", "audio_studio", SubscriptionTier.FREE, "Part 1: 12 AI Tools", "Live Android TTS + Cue Builder"),
        StudioToolEntry("tool_10", "10. Team Studio", "Shared roles, review notes & workspace permissions", "Collaboration", "tool_workbench:tool_10", SubscriptionTier.ULTIMATE, "Part 1: 12 AI Tools", "Requires Cloud Sync Backend"),
        StudioToolEntry("tool_11", "11. Creator Marketplace", "Templates, LUTs, 3D assets & prompt packs", "Creator", "creator_tools", SubscriptionTier.FREE, "Part 1: 12 AI Tools", "Local Marketplace Catalog"),
        StudioToolEntry("tool_12", "12. AI Content Growth Assistant", "YouTube ideas, Shorts hooks, thumbnails & SEO tags", "Creator", "creator_tools", SubscriptionTier.FREE, "Part 1: 12 AI Tools", "Local Prompt + Cloud AI Ready"),

        // PART 2: 15 PROFESSIONAL TOOLS
        StudioToolEntry("tool_13", "13. AI Script-to-Movie Studio", "Scripts into scenes, storyboards, shots & assembled clips", "Production", "video_studio", SubscriptionTier.PREMIUM, "Part 2: 15 Pro Tools", "Local Plan + Cloud AI Ready"),
        StudioToolEntry("tool_14", "14. Advanced Color & Audio Studio", "ColorMatrix grading, LUTs, brightness/contrast & TTS mix", "Photo", "photo_studio", SubscriptionTier.FREE, "Part 2: 15 Pro Tools", "Live ColorMatrix Engine"),
        StudioToolEntry("tool_15", "15. AI Dubbing & Translation", "EN/HI translation, localized speech & subtitle tracks", "Audio", "audio_studio", SubscriptionTier.PREMIUM, "Part 2: 15 Pro Tools", "Live EN/HI TTS"),
        StudioToolEntry("tool_16", "16. Cloud Collaboration", "Shared projects, review status & permission controls", "Collaboration", "tool_workbench:tool_16", SubscriptionTier.ULTIMATE, "Part 2: 15 Pro Tools", "Requires Cloud Sync Backend"),
        StudioToolEntry("tool_17", "17. Stock Media Library", "Searchable licensed templates, LUTs & 3D worlds", "Storage", "projects", SubscriptionTier.FREE, "Part 2: 15 Pro Tools", "Local Asset Vault"),
        StudioToolEntry("tool_18", "18. Autosave & Version Recovery", "JSON snapshots, version counter & verified restore", "Storage", "account", SubscriptionTier.FREE, "Part 2: 15 Pro Tools", "Verified Local FilesDir Backup"),
        StudioToolEntry("tool_19", "19. AI Face & Object Tracking", "Masking, tracking keyframes & subject isolation flags", "Editor", "tool_workbench:tool_19", SubscriptionTier.PREMIUM, "Part 2: 15 Pro Tools", "Keyframe Workflow + ML API Pending"),
        StudioToolEntry("tool_20", "20. Smart Silence Remover", "Detect pauses, trim dead air & tighten dialogue pacing", "Audio", "tool_workbench:tool_20", SubscriptionTier.FREE, "Part 2: 15 Pro Tools", "Timeline Trim Preset"),
        StudioToolEntry("tool_21", "21. AI Video Restoration", "Denoise, stabilization, frame interpolation & upscale spec", "Video", "tool_workbench:tool_21", SubscriptionTier.ULTIMATE, "Part 2: 15 Pro Tools", "Requires Cloud GPU Endpoint"),
        StudioToolEntry("tool_22", "22. Batch Generation", "Submit multiple queued jobs with progress tracking", "Production", "brand_kit_studio", SubscriptionTier.PREMIUM, "Part 2: 15 Pro Tools", "Live Queue Manager"),
        StudioToolEntry("tool_23", "23. Brand Kit Studio", "Reusable brand colors, typography, logos & watermark", "Creator", "brand_kit_studio", SubscriptionTier.FREE, "Part 2: 15 Pro Tools", "Live Local Brand Kit"),
        StudioToolEntry("tool_24", "24. Social Media Publisher", "Prepare & validate posts for authorized official APIs", "Creator", "tool_workbench:tool_24", SubscriptionTier.PREMIUM, "Part 2: 15 Pro Tools", "Requires OAuth Account Connection"),
        StudioToolEntry("tool_25", "25. Templates & Presets", "High-CTR thumbnails, Reels framing & LUT presets", "Creator", "creator_tools", SubscriptionTier.FREE, "Part 2: 15 Pro Tools", "Live Local Presets"),
        StudioToolEntry("tool_26", "26. Proxy Editing", "Lightweight preview proxy workflow for large files", "Editor", "tool_workbench:tool_26", SubscriptionTier.FREE, "Part 2: 15 Pro Tools", "Local Proxy Settings"),
        StudioToolEntry("tool_27", "27. Custom Workspace", "Configure panels, shortcuts & preferred studio layout", "Account", "brand_kit_studio", SubscriptionTier.FREE, "Part 2: 15 Pro Tools", "Live Preferences"),

        // PART 3: 3 SPECIAL AI SYSTEMS
        StudioToolEntry("tool_28", "28. One Prompt – Complete Movie", "11-stage editable pipeline from prompt to movie export", "Production", "one_prompt_movie", SubscriptionTier.PREMIUM, "Part 3: 3 Special AI Systems", "11-Stage Interactive Pipeline"),
        StudioToolEntry("tool_29", "29. AI Studio Assistant", "Natural-language copilot with safety & confirmation gate", "AI Agent", "super_assistant", SubscriptionTier.FREE, "Part 3: 3 Special AI Systems", "Live Router + Cloud AI Ready"),
        StudioToolEntry("tool_30", "30. Smart Quality Engine", "Inspect resolution, audio, safety, consent & export readiness", "Production", "quality_engine", SubscriptionTier.FREE, "Part 3: 3 Special AI Systems", "Live Pre-Export Inspector")
    )

    val defaultAiModels: List<AiModelConfig> = listOf(
        AiModelConfig("gemini_flash", "Gemini 2.5 Flash (Director & Scripts)", "Text, Scripts, Storyboards, QA", "Awaiting Firebase AI Logic", true),
        AiModelConfig("veo_video", "Veo Video Diffusion Engine", "Text/Image-to-Video Generation", "External Cloud Endpoint Required", false),
        AiModelConfig("imagen_pro", "Imagen 3 Visual Engine", "4K Concept Art & Thumbnails", "Awaiting Firebase AI Logic", false),
        AiModelConfig("ondevice_tts", "Android Neural TextToSpeech", "EN / HI Voiceover Synthesis", "Live On-Device", true),
        AiModelConfig("ondevice_camerax", "Android CameraX + Camera2 Probe", "Live Sensor Preview & Telemetry", "Live On-Device", true)
    )
}
