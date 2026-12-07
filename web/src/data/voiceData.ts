export type VoiceCategory = "BOY_CREATORS" | "ALL" | "VIRAL_REEL" | "GEMINI_AI";

export interface VoiceDeliveryTone {
  id: string;
  label: string;
  iconEmoji: string;
  rateModifier: number;
  pitchModifier: number;
}

export interface VoicePersona {
  id: string;
  name: string;
  roleDesc: string;
  gender: "Male" | "Female";
  badge: string;
  avatarColor: string;
  defaultRate: number;
  defaultPitch: number;
  isGeminiVoice?: boolean;
  geminiVoiceName?: string;
  category: VoiceCategory;
  isBoyVoice?: boolean;
  vibeTag: string;
  preferredLocale: string;
  sampleQuote?: string;
}

export type BackgroundBoxStyle = "NONE" | "ROUNDED_PILL" | "FULL_BAR" | "TRANSLUCENT_DARK";
export type AnimationEffectType = "POP_SCALE" | "BOUNCE" | "FADE" | "NONE";
export type ChunkDisplayMode = "ONE_WORD" | "WORDS_2_TO_3" | "FULL_SENTENCE";

export interface CaptionWord {
  id: string;
  text: string;
  startMs: number;
  endMs: number;
}

export interface CaptionChunk {
  id: string;
  words: CaptionWord[];
  startMs: number;
  endMs: number;
  text: string;
}

export interface CaptionStyle {
  presetName: string;
  activeWordColorHex: string;
  inactiveWordColorHex: string;
  strokeColorHex: string;
  strokeWidthDp: number;
  shadowColorHex: string;
  backgroundColorHex: string;
  backgroundStyle: BackgroundBoxStyle;
  fontSizeSp: number;
  isBold: boolean;
  isAllCaps: boolean;
  positionYRatio: number;
  animationEffect: AnimationEffectType;
  chunkMode: ChunkDisplayMode;
}

export const VOICE_CATEGORIES: { id: VoiceCategory; label: string }[] = [
  { id: "BOY_CREATORS", label: "👦 Boy Voices (Reels)" },
  { id: "ALL", label: "🎙️ All Voices" },
  { id: "VIRAL_REEL", label: "🔥 Viral Creators" },
  { id: "GEMINI_AI", label: "✨ Gemini Neural AI" }
];

export const DELIVERY_TONES: VoiceDeliveryTone[] = [
  { id: "viral", label: "Viral Reel", iconEmoji: "🔥", rateModifier: 1.12, pitchModifier: 1.05 },
  { id: "energetic", label: "High Energy", iconEmoji: "⚡", rateModifier: 1.2, pitchModifier: 1.15 },
  { id: "sarcastic", label: "Sarcastic Rant", iconEmoji: "😏", rateModifier: 1.1, pitchModifier: 1.02 },
  { id: "dramatic", label: "Dramatic", iconEmoji: "🎬", rateModifier: 0.92, pitchModifier: 0.88 },
  { id: "cinematic", label: "Cinematic", iconEmoji: "🍿", rateModifier: 0.9, pitchModifier: 0.85 },
  { id: "casual", label: "Casual Story", iconEmoji: "☕", rateModifier: 1.0, pitchModifier: 1.0 },
  { id: "hype", label: "Hype / Hook", iconEmoji: "🚀", rateModifier: 1.25, pitchModifier: 1.1 }
];

export const VIRAL_TEMPLATES: { title: string; script: string }[] = [
  {
    title: "🔥 Ghar Ka Ladka",
    script:
      "Aur main ghar ka vo ladka hun jiske bahar jaate hi ghar walon ki 50 se 100 calls aane lagengi... lekin agar main ghar mein hi rahun toh koi paani tak bhi nahi poochhega! Faahhhh!"
  },
  {
    title: "📞 Sarcastic Calls",
    script:
      "Ghar se bahar jaate hi aise call karenge jaise meri vajah se koi bahut hi important kaam ruka pada hai... Agar aapke saath bhi aisa hota hai toh follow karke comment karo!"
  },
  {
    title: "🎒 College Exams",
    script:
      "Assignments submit karne ka last date kal hai, aur maine abhi tak subject ka syllabus bhi nahi dekha hai!"
  },
  {
    title: "🎮 3 AM Gamer",
    script:
      "Bro ek round aur bolke main raat ke teen baje tak rank push kar raha tha... and guess what? Rank drop ho gaya aur subah 8 AM lecture hai!"
  },
  {
    title: "🚀 Tech Hacks",
    script:
      "Save this reel right now! These 3 AI websites will literally do your college homework and assignments in 10 seconds."
  },
  {
    title: "⚡ Viral Reel Hook",
    script:
      "Stop scrolling! If you want to create viral short-form videos with animated CapCut captions, here is the secret formula."
  }
];

export const VOICE_PERSONAS: VoicePersona[] = [
  {
    id: "boy_kabir_desireel",
    name: "Kabir (Desi Boy)",
    roleDesc: "Exact reference video style: relatable Indian boy monologue, sarcastic, punchy & expressive",
    gender: "Male",
    badge: "Ref Video Vibe",
    avatarColor: "#F59E0B",
    defaultRate: 1.14,
    defaultPitch: 1.05,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Ghar Ka Ladka",
    preferredLocale: "hi-IN",
    sampleQuote:
      "Aur main ghar ka vo ladka hun jiske bahar jaate hi ghar walon ki 50 se 100 calls aane lagengi!"
  },
  {
    id: "boy_aarav_anime",
    name: "Aarav (Anime Boy)",
    roleDesc: "High-energy expressive anime reel protagonist, dramatic reactions and passionate rants",
    gender: "Male",
    badge: "Anime Dub",
    avatarColor: "#8B5CF6",
    defaultRate: 1.18,
    defaultPitch: 1.12,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Anime Protagonist",
    preferredLocale: "hi-IN",
    sampleQuote: "Ye impossible hai! Ab main is situation ko apne dum par handle karke dikhaunga!"
  },
  {
    id: "boy_rohan_college",
    name: "Rohan (College Guy)",
    roleDesc: "Effortless, funny storytelling about hostel life, exams, and broke engineering student struggles",
    gender: "Male",
    badge: "Hostel Life",
    avatarColor: "#06B6D4",
    defaultRate: 1.08,
    defaultPitch: 0.98,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Desi College",
    preferredLocale: "hi-IN",
    sampleQuote: "Exam kal subah aath baje hai, aur main abhi tak subject ka naam search kar raha hun!"
  },
  {
    id: "boy_vivaan_sarcastic",
    name: "Vivaan (Sarcastic Rant)",
    roleDesc: "Deadpan witty complaints about daily family drama and hilarious relatable moments",
    gender: "Male",
    badge: "Sarcasm Master",
    avatarColor: "#EC4899",
    defaultRate: 1.1,
    defaultPitch: 1.02,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Sarcastic Rant",
    preferredLocale: "hi-IN",
    sampleQuote: "Ghar se bahar jaate hi aise call karenge jaise meri vajah se koi desh ka budget ruka pada ho!"
  },
  {
    id: "boy_aryan_gamer",
    name: "Aryan (Gamer Boy)",
    roleDesc: "Fast, energetic, high adrenaline gaming clips, clutch hooks and streamer reactions",
    gender: "Male",
    badge: "Gamer Clutches",
    avatarColor: "#10B981",
    defaultRate: 1.24,
    defaultPitch: 1.14,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Hype Gamer",
    preferredLocale: "en-IN",
    sampleQuote: "Bro wait till the end! How did I even survive that insane 1v4 clutch in the final circle?!"
  },
  {
    id: "boy_dev_tech",
    name: "Dev (Tech Explainer)",
    roleDesc: "Crisp, modern, punchy explanatory delivery for AI tools, shortcuts and student lifehacks",
    gender: "Male",
    badge: "Tech Hacks",
    avatarColor: "#3B82F6",
    defaultRate: 1.16,
    defaultPitch: 0.96,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Tech Explainer",
    preferredLocale: "en-IN",
    sampleQuote: "Save this reel right now! These 3 AI websites will do your homework and assignments in 10 seconds."
  },
  {
    id: "boy_kunal_teen",
    name: "Kunal (Teen / School)",
    roleDesc: "Youthful, mischievous, energetic school boy voice for funny childhood nostalgia reels",
    gender: "Male",
    badge: "Teen Boy",
    avatarColor: "#F97316",
    defaultRate: 1.16,
    defaultPitch: 1.22,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "School Boy",
    preferredLocale: "hi-IN",
    sampleQuote: "Maine bola homework ghar pe bhool gaya, teacher ne bola register kholke dikhao!"
  },
  {
    id: "boy_yash_hustle",
    name: "Yash (Hustle & Gym)",
    roleDesc: "Punchy, disciplined, motivational delivery for workout reels and self-improvement shorts",
    gender: "Male",
    badge: "Gym Grind",
    avatarColor: "#EF4444",
    defaultRate: 1.12,
    defaultPitch: 0.92,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Hustle Boy",
    preferredLocale: "en-IN",
    sampleQuote: "Nobody cares about your excuses. Wake up at 5 AM, hit the gym, and build your discipline."
  },
  {
    id: "boy_samir_midnight",
    name: "Samir (Midnight POV)",
    roleDesc: "Gentle, calm, warm aesthetic storyteller for emotional thoughts and late-night aesthetic reels",
    gender: "Male",
    badge: "Aesthetic POV",
    avatarColor: "#6366F1",
    defaultRate: 0.96,
    defaultPitch: 0.9,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Midnight Story",
    preferredLocale: "hi-IN",
    sampleQuote: "Kabhi kabhi raat ke 2 baje akele baithkar socho toh pata chalta hai ki hum kitna aage aa gaye."
  },
  {
    id: "boy_rishi_meme",
    name: "Rishi (Meme & Slang)",
    roleDesc: "Rapid-fire Gen-Z slang, witty comic timing, pop culture commentary and viral audio dubs",
    gender: "Male",
    badge: "Viral Slang",
    avatarColor: "#14B8A6",
    defaultRate: 1.22,
    defaultPitch: 1.08,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Meme King",
    preferredLocale: "hi-IN",
    sampleQuote: "Bro ne socha tha cool aesthetic reel banayega, par background me mummy ne sabzi laane ko bol diya!"
  },
  {
    id: "boy_arjun_mystery",
    name: "Arjun (Mystery Reel)",
    roleDesc: "Gripping, suspenseful narrative voice for crime stories, thriller facts, and plot twist storytelling",
    gender: "Male",
    badge: "Thriller Facts",
    avatarColor: "#475569",
    defaultRate: 1.04,
    defaultPitch: 0.95,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Mystery Story",
    preferredLocale: "hi-IN",
    sampleQuote: "Ek aisi mysterious ghatna jiska explanation aaj tak duniya ke kisi scientist ke paas nahi hai!"
  },
  {
    id: "boy_neil_vlogger",
    name: "Neil (Daily Vlogger)",
    roleDesc: "Friendly, conversational daily life vlogger boy voice, upbeat and easygoing narrative cadence",
    gender: "Male",
    badge: "Daily Vlogger",
    avatarColor: "#EAB308",
    defaultRate: 1.06,
    defaultPitch: 1.02,
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Daily Vlog",
    preferredLocale: "en-IN",
    sampleQuote: "Welcome back to day 47 of romanticizing my normal life and searching for the best chai in the city!"
  },
  {
    id: "gemini_puck",
    name: "Puck (Gemini AI Boy)",
    roleDesc: "Playful, expressive, animated boy voice synthesized by Google Gemini Neural AI",
    gender: "Male",
    badge: "Gemini AI",
    avatarColor: "#4F46E5",
    defaultRate: 1.08,
    defaultPitch: 1.04,
    isGeminiVoice: true,
    geminiVoiceName: "Puck",
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Neural AI Boy",
    preferredLocale: "en-US",
    sampleQuote: "What is up everyone! Let us create an unforgettable viral reel today!"
  },
  {
    id: "gemini_charon",
    name: "Charon (Gemini Guy)",
    roleDesc: "Confident, sharp, tech-savvy guy voice synthesized by Google Gemini Neural AI",
    gender: "Male",
    badge: "Gemini AI",
    avatarColor: "#0284C7",
    defaultRate: 1.05,
    defaultPitch: 0.98,
    isGeminiVoice: true,
    geminiVoiceName: "Charon",
    category: "BOY_CREATORS",
    isBoyVoice: true,
    vibeTag: "Gemini Creator",
    preferredLocale: "en-US",
    sampleQuote: "Here is the exact blueprint you need to automate your content creation workflow."
  },
  {
    id: "adam_hormozi",
    name: "Adam",
    roleDesc: "Bold, authoritative voice for high-impact hooks & business reels",
    gender: "Male",
    badge: "Hormozi Style",
    avatarColor: "#8B5CF6",
    defaultRate: 1.12,
    defaultPitch: 0.9,
    category: "VIRAL_REEL",
    vibeTag: "Business Hook",
    preferredLocale: "en-US"
  },
  {
    id: "rachel_viral",
    name: "Rachel",
    roleDesc: "Energetic, clear and friendly reel narration voice",
    gender: "Female",
    badge: "Reel Favorite",
    avatarColor: "#EC4899",
    defaultRate: 1.1,
    defaultPitch: 1.15,
    category: "VIRAL_REEL",
    vibeTag: "Vibrant Host",
    preferredLocale: "en-US"
  },
  {
    id: "antoni_story",
    name: "Antoni",
    roleDesc: "Confident, smooth pacing with clear articulation",
    gender: "Male",
    badge: "Storyteller",
    avatarColor: "#06B6D4",
    defaultRate: 1.05,
    defaultPitch: 0.98,
    category: "VIRAL_REEL",
    vibeTag: "Documentary",
    preferredLocale: "en-US"
  },
  {
    id: "bella_aesthetic",
    name: "Bella",
    roleDesc: "Soft, warm and engaging lifestyle narration",
    gender: "Female",
    badge: "Vlogger",
    avatarColor: "#F59E0B",
    defaultRate: 1.0,
    defaultPitch: 1.08,
    category: "VIRAL_REEL",
    vibeTag: "Lifestyle",
    preferredLocale: "en-US"
  },
  {
    id: "josh_deep",
    name: "Josh",
    roleDesc: "Deep, resonant cinematic voice for documentaries",
    gender: "Male",
    badge: "Cinematic",
    avatarColor: "#6366F1",
    defaultRate: 0.95,
    defaultPitch: 0.8,
    category: "VIRAL_REEL",
    vibeTag: "Deep Cinema",
    preferredLocale: "en-US"
  },
  {
    id: "sam_tech",
    name: "Sam",
    roleDesc: "Fast, punchy delivery for tech hacks & top-3 lists",
    gender: "Male",
    badge: "Fast Tech",
    avatarColor: "#10B981",
    defaultRate: 1.2,
    defaultPitch: 1.02,
    category: "VIRAL_REEL",
    vibeTag: "Speed Hack",
    preferredLocale: "en-US"
  },
  {
    id: "gemini_fenrir",
    name: "Fenrir (Gemini)",
    roleDesc: "Deep, rich cinematic narrator from Google Gemini",
    gender: "Male",
    badge: "Gemini AI",
    avatarColor: "#0284C7",
    defaultRate: 0.98,
    defaultPitch: 0.95,
    isGeminiVoice: true,
    geminiVoiceName: "Fenrir",
    category: "GEMINI_AI",
    vibeTag: "Deep Voice",
    preferredLocale: "en-US"
  },
  {
    id: "gemini_kore",
    name: "Kore (Gemini)",
    roleDesc: "Warm, balanced natural studio speech from Google Gemini",
    gender: "Female",
    badge: "Gemini AI",
    avatarColor: "#D946EF",
    defaultRate: 1.02,
    defaultPitch: 1.0,
    isGeminiVoice: true,
    geminiVoiceName: "Kore",
    category: "GEMINI_AI",
    vibeTag: "Warm Natural",
    preferredLocale: "en-US"
  }
];

export const CAPTION_PRESETS: CaptionStyle[] = [
  {
    presetName: "CapCut Viral Yellow",
    activeWordColorHex: "#FFE600",
    inactiveWordColorHex: "#FFFFFF",
    strokeColorHex: "#000000",
    strokeWidthDp: 7,
    shadowColorHex: "#E6000000",
    backgroundColorHex: "rgba(0, 0, 0, 0.45)",
    backgroundStyle: "ROUNDED_PILL",
    fontSizeSp: 32,
    isBold: true,
    isAllCaps: true,
    positionYRatio: 0.72,
    animationEffect: "POP_SCALE",
    chunkMode: "WORDS_2_TO_3"
  },
  {
    presetName: "Hormozi Punch",
    activeWordColorHex: "#FFEB3B",
    inactiveWordColorHex: "#F8FAFC",
    strokeColorHex: "#000000",
    strokeWidthDp: 9,
    shadowColorHex: "#FF000000",
    backgroundColorHex: "transparent",
    backgroundStyle: "NONE",
    fontSizeSp: 36,
    isBold: true,
    isAllCaps: true,
    positionYRatio: 0.72,
    animationEffect: "BOUNCE",
    chunkMode: "ONE_WORD"
  },
  {
    presetName: "Cyber Neon Cyan",
    activeWordColorHex: "#00F5D4",
    inactiveWordColorHex: "#E2E8F0",
    strokeColorHex: "#0F172A",
    strokeWidthDp: 6,
    shadowColorHex: "#8000F5D4",
    backgroundColorHex: "rgba(9, 13, 22, 0.55)",
    backgroundStyle: "ROUNDED_PILL",
    fontSizeSp: 30,
    isBold: true,
    isAllCaps: true,
    positionYRatio: 0.72,
    animationEffect: "POP_SCALE",
    chunkMode: "WORDS_2_TO_3"
  },
  {
    presetName: "TikTok Flame Red",
    activeWordColorHex: "#FF3D00",
    inactiveWordColorHex: "#FFFFFF",
    strokeColorHex: "#000000",
    strokeWidthDp: 6,
    shadowColorHex: "#99FF3D00",
    backgroundColorHex: "rgba(0, 0, 0, 0.52)",
    backgroundStyle: "ROUNDED_PILL",
    fontSizeSp: 30,
    isBold: true,
    isAllCaps: true,
    positionYRatio: 0.72,
    animationEffect: "POP_SCALE",
    chunkMode: "WORDS_2_TO_3"
  },
  {
    presetName: "Beast Lime Glow",
    activeWordColorHex: "#22C55E",
    inactiveWordColorHex: "#FFFFFF",
    strokeColorHex: "#000000",
    strokeWidthDp: 8,
    shadowColorHex: "#8022C55E",
    backgroundColorHex: "rgba(0, 0, 0, 0.40)",
    backgroundStyle: "ROUNDED_PILL",
    fontSizeSp: 32,
    isBold: true,
    isAllCaps: true,
    positionYRatio: 0.72,
    animationEffect: "BOUNCE",
    chunkMode: "WORDS_2_TO_3"
  },
  {
    presetName: "Clean Minimal Box",
    activeWordColorHex: "#38BDF8",
    inactiveWordColorHex: "#FFFFFF",
    strokeColorHex: "transparent",
    strokeWidthDp: 0,
    shadowColorHex: "transparent",
    backgroundColorHex: "rgba(15, 23, 42, 0.65)",
    backgroundStyle: "TRANSLUCENT_DARK",
    fontSizeSp: 26,
    isBold: false,
    isAllCaps: false,
    positionYRatio: 0.72,
    animationEffect: "FADE",
    chunkMode: "FULL_SENTENCE"
  }
];
