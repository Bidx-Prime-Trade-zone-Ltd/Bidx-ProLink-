import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { supportGreetingReply, supportGreetingPrefix, supportMessageIntent, supportAttachmentCorrectionReply, supportAttachmentCategory, supportAccountLookupChoice, supportAiExtractText, supportSensitiveContentFindings, supportParseVisionAnalysis, supportMarkdownConversionText, supportConvertWithWorkersAI, supportUnreadUserCount } from "./index.js";

test("greeting replies match the user's exact greeting and include their first name", () => {
  assert.equal(supportGreetingReply("Good morning", "Ada"), "Good morning, Ada. How may I help you today?");
  assert.equal(supportGreetingReply("GOOD AFTERNOON!", "Ada"), "Good afternoon, Ada. How may I help you today?");
  assert.equal(supportGreetingReply("Good evening", "Ada"), "Good evening, Ada. How may I help you today?");
  assert.equal(supportGreetingReply("Hiiii", "Ada"), "Hi, Ada. How may I help you today?");
  assert.equal(supportGreetingReply("Hii", "Ada"), "Hi, Ada. How may I help you today?");
  assert.equal(supportGreetingReply("Hello there", "Ada"), "Hello, Ada. How may I help you today?");
});

test("ProLink does not greet when the message is not a greeting by itself", () => {
  assert.equal(supportGreetingReply("Can you tell me about this app?", "Ada"), "");
  assert.equal(supportGreetingReply("Hi, can you help me register?", "Ada"), "");
  assert.equal(supportGreetingReply("Thank you", "Ada"), "");
});

test("greetings followed by questions are preserved without replacing the question", () => {
  assert.equal(supportGreetingPrefix("Good morning, can you explain ProLink?", "Ada"), "Good morning, Ada.");
  assert.equal(supportGreetingPrefix("Hi, how do I register?", "Ada"), "Hi, Ada.");
  assert.equal(supportGreetingPrefix("Can you explain ProLink?", "Ada"), "");
});

test("contextual confirmation accepts an offered Admin handover", () => {
  const history = [{ sender_role: "ai", content: "I can send a handover request to a human Admin for you." }];
  assert.equal(supportMessageIntent("Okay", history), "confirm_human_admin");
  assert.equal(supportMessageIntent("Go ahead", history), "confirm_human_admin");
  assert.equal(supportMessageIntent("Okay, please do.", history), "confirm_human_admin");
  assert.equal(supportMessageIntent("Okay, go ahead.", history), "confirm_human_admin");
  assert.equal(supportMessageIntent("Sounds good, proceed.", history), "confirm_human_admin");
});

test("private account lookups require contextual consent and respect refusal", () => {
  const permission = [{ sender_role: "ai", content: "Would you like me to check your subscription status securely? I need to access your account information." }];
  for (const message of ["Okay", "OK", "Yes", "Sure", "Go ahead", "Please do", "Proceed"]) {
    assert.equal(supportAccountLookupChoice(message, permission), "accept", message);
    assert.equal(supportMessageIntent(message, permission), "confirm_account_lookup", message);
  }
  for (const message of ["No", "No thanks", "Not now", "Cancel", "I decline"]) {
    assert.equal(supportAccountLookupChoice(message, permission), "decline", message);
    assert.equal(supportMessageIntent(message, permission), "decline_account_lookup", message);
  }
});

test("timeout or unrelated assistant messages do not create account consent", () => {
  const unrelated = [{ sender_role: "ai", content: "Your support session has expired. The AI Assistant is available again." }];
  assert.equal(supportAccountLookupChoice("No", unrelated), "none");
  assert.equal(supportAccountLookupChoice("Okay", unrelated), "none");
  assert.equal(supportMessageIntent("Okay", []), "acknowledgement");
  assert.equal(supportMessageIntent("No", []), "decline");
});

test("account lookup permission is not inferred from unrelated assistant questions", () => {
  const history = [{ sender_role: "ai", content: "Would you like me to explain how Professional Membership works?" }];
  assert.equal(supportAccountLookupChoice("Okay", history), "none");
  assert.equal(supportMessageIntent("Go ahead", history), "general");
});

test("direct Admin requests and refusals are distinguished", () => {
  assert.equal(supportMessageIntent("I want to talk to Admin", []), "human_admin_request");
  assert.equal(supportMessageIntent("Can you connect me to a human Admin?", []), "human_admin_request");
  assert.equal(supportMessageIntent("No, don't connect me to Admin", []), "decline");
});

test("standalone acknowledgements are not treated as blanket permission", () => {
  assert.equal(supportMessageIntent("Okay", []), "acknowledgement");
  assert.equal(supportMessageIntent("Thank you", []), "thanks");
});

test("accidental attachment corrections receive a short contextual response", () => {
  const history = [
    { sender_role: "ai", content: "I’ve received your text document and extracted its readable text. It is securely attached and pinned for Admin review." },
    { sender_role: "user", content: "Text document received: application.pdf. Extracted text: ..." }
  ];
  for (const message of ["It was a mistake", "That was a mistake.", "I uploaded it by mistake", "I sent it by mistake", "Wrong file", "Please ignore the document", "It was accidental"]) {
    assert.equal(
      supportAttachmentCorrectionReply(message, history),
      "No problem—I understand the upload was accidental. We can leave that file aside and continue with your original question. What would you like help with?",
      message
    );
  }
});

test("attachment correction does not trigger without an immediately preceding attachment acknowledgement", () => {
  assert.equal(supportAttachmentCorrectionReply("It was a mistake", []), "");
  assert.equal(supportAttachmentCorrectionReply("It was a mistake", [
    { sender_role: "ai", content: "Your membership is active." },
    { sender_role: "user", content: "I paid yesterday." }
  ]), "");
  assert.equal(supportAttachmentCorrectionReply("It was a mistake", [
    { sender_role: "ai", content: "I’ve received your file and pinned it for Admin review." },
    { sender_role: "user", content: "Can you help me with my profile?" }
  ]), "");
  assert.equal(supportAttachmentCorrectionReply("It was a mistake", [
    { sender_role: "ai", content: "I’ve received your text document and pinned it for Admin review." },
    { sender_role: "user", content: "My original question is about membership." }
  ]), "");
});

test("attachments are classified from filename and MIME type", () => {
  assert.equal(supportAttachmentCategory("trade-certificate.pdf", "application/pdf"), "professional_certificate");
  assert.equal(supportAttachmentCategory("payment-receipt.pdf", "application/pdf"), "payment_receipt_or_invoice");
  assert.equal(supportAttachmentCategory("my-screenshot.png", "image/png"), "screenshot");
  assert.equal(supportAttachmentCategory("portfolio.jpg", "image/jpeg"), "image_or_portfolio_photo");
  assert.equal(supportAttachmentCategory("application.pdf", "application/pdf"), "document");
});

test("AI response extraction handles Workers AI and OpenAI-compatible response shapes", () => {
  assert.equal(supportAiExtractText({ response: "Hello there" }), "Hello there");
  assert.equal(supportAiExtractText({ choices: [{ message: { content: "How can I help?" } }] }), "How can I help?");
  assert.equal(supportAiExtractText({ output: [{ content: [{ type: "text", text: "I can assist." }] }] }), "I can assist.");
  assert.equal(supportAiExtractText({ result: { response: "A nested response." } }), "A nested response.");
  assert.equal(supportAiExtractText({ success: false, errors: [{ message: "Inference unavailable" }] }), "");
  assert.equal(supportAiExtractText({ response: "" }), "");
});

test("clear conversation endings are identified and do not become generic thanks", () => {
  for (const message of ["bye", "goodbye", "that's all", "I'm done", "nothing else", "talk later", "see you", "thanks, bye", "I'm fine now", "all done"]) {
    assert.equal(supportMessageIntent(message, []), "chat_ending", message);
  }
  assert.equal(supportMessageIntent("thank you", []), "thanks");
  assert.equal(supportMessageIntent("thanks for explaining the membership", []), "general");
});

test("expanded informal and Nigerian-style greetings are handled deterministically", () => {
  for (const message of ["How far", "How far o!", "What's up", "Wassup", "Good day", "GOOD DAY!", "Hi 👋", "Hello there 😊", "Heyyy"]) {
    assert.notEqual(supportGreetingReply(message, "Ada"), "", message);
  }
  assert.equal(supportGreetingReply("How far", "Ada"), "Hello, Ada. How may I help you today?");
  assert.equal(supportGreetingReply("Good day", "Ada"), "Good day, Ada. How may I help you today?");
  assert.equal(supportGreetingReply("Hi 👋", "Ada"), "Hi, Ada. How may I help you today?");
});

test("expanded greeting prefixes acknowledge openers without replacing the request", () => {
  assert.equal(supportGreetingPrefix("How far, how do I register?", "Ada"), "Hello, Ada.");
  assert.equal(supportGreetingPrefix("What's up! How do I upload photos?", "Ada"), "Hello, Ada.");
  assert.equal(supportGreetingPrefix("Good day, where is Professional Membership?", "Ada"), "Good day, Ada.");
  assert.equal(supportGreetingPrefix("Hi 👋, can you help me?", "Ada"), "Hi, Ada.");
  assert.equal(supportGreetingPrefix("Can you help me register?", "Ada"), "");
});

test("goodbye intent does not override direct Admin requests or account consent", () => {
  const permission = [{ sender_role: "ai", content: "Would you like me to check your membership status securely?" }];
  assert.equal(supportMessageIntent("Yes, please", permission), "confirm_account_lookup");
  assert.equal(supportMessageIntent("I want to talk to a human Admin", []), "human_admin_request");
});

test("Admin support unread notifications count distinct users, not messages", () => {
  const unread = [
    { conversation_id: "user-a", sender_role: "user", read_at: null },
    { conversation_id: "user-a", sender_role: "user", read_at: null },
    { conversation_id: "user-a", sender_role: "user", read_at: null },
    { conversation_id: "user-b", sender_role: "user", read_at: null },
    { conversation_id: "user-c", sender_role: "user", read_at: "2026-11-27T10:00:00Z" },
    { conversation_id: "user-b", sender_role: "ai", read_at: null }
  ];
  const conversations = [
    { id: "user-a", user_id: "account-a" },
    { id: "user-b", user_id: "account-b" },
    { id: "user-c", user_id: "account-c" }
  ];
  assert.equal(supportUnreadUserCount(unread, conversations), 2);
  assert.equal(supportUnreadUserCount([], conversations), 0);
});

test("Cloudflare Workers AI is primary and OpenRouter is the text and vision fallback", () => {
  const source = readFileSync(new URL("./index.js", import.meta.url), "utf8");
  const aiStart = source.indexOf("async function supportAiReply");
  const aiEnd = source.indexOf("async function supportMessages", aiStart);
  const aiSource = source.slice(aiStart, aiEnd);
  assert.ok(aiSource.indexOf("env.AI.run(PROLINK_SUPPORT_TEXT_MODEL") < aiSource.indexOf("env.OPENROUTER_API_KEY"));
  assert.ok(aiSource.includes('env.OPENROUTER_MODEL||"openrouter/free"'));
  assert.ok(aiSource.includes("https://openrouter.ai/api/v1/chat/completions"));
  assert.ok(aiSource.includes("HTTP-Referer"));
  assert.ok(aiSource.includes("X-Title"));
  assert.ok(source.includes("env.AI.run(PROLINK_SUPPORT_VISION_MODEL"));
  assert.ok(source.includes("OPENROUTER_VISION_MODEL"));
});

test("ProLink remains the assistant's primary role while broad general knowledge is enabled", () => {
  const source = readFileSync(new URL("./index.js", import.meta.url), "utf8");
  assert.ok(source.includes("BROAD LANGUAGE UNDERSTANDING AND HUMAN-ERROR TOLERANCE"));
  assert.ok(source.includes("Nigerian English and other international English varieties"));
  assert.ok(source.includes("misspellings"));
  assert.ok(source.includes("WIDE GENERAL KNOWLEDGE WITH PROLINK-FIRST PRIORITY"));
  assert.ok(source.includes("do not refuse merely because a question is not about ProLink"));
  assert.ok(source.includes("PRIMARY ROLE — PROLINK APP ADMINISTRATOR AND NAVIGATION GUIDE"));
  assert.ok(source.includes("ATTACHMENT UNDERSTANDING AND SECURITY"));
});

test("ProLink AI keeps a larger answer budget for comprehensive questions", () => {
  const source = readFileSync(new URL("./index.js", import.meta.url), "utf8");
  assert.ok(source.includes("broadRequest?2200"));
  assert.ok(source.includes("latestUserMessage.length<90?850:1400"));
});

test("sensitive attachment scanning detects credential patterns without returning the secret", () => {
  assert.deepEqual(supportSensitiveContentFindings("password: hunter2"), ["password_or_secret"]);
  assert.ok(supportSensitiveContentFindings("Authorization: Bearer abcdefghijklmnopqrstuvwxyz").includes("bearer_token"));
  assert.ok(supportSensitiveContentFindings("-----BEGIN RSA PRIVATE KEY-----").includes("private_key"));
  assert.ok(supportSensitiveContentFindings("ghp_abcdefghijklmnopqrstuvwxyz1234567890").includes("cloud_or_api_key"));
  assert.ok(supportSensitiveContentFindings("Card number: 4111 1111 1111 1111").includes("payment_card"));
  assert.deepEqual(supportSensitiveContentFindings("Reference: 1234567890123456"), []);
  assert.deepEqual(supportSensitiveContentFindings("A normal professional CV with skills and experience."), []);
});

test("vision analysis safely extracts image description and credential flags", () => {
  const result = supportParseVisionAnalysis('{"description":"A screenshot of a login page","visible_text":"Email field and Sign in button","sensitive_detected":true,"sensitive_findings":["password"]}');
  assert.equal(result.description, "A screenshot of a login page");
  assert.equal(result.visible_text, "Email field and Sign in button");
  assert.equal(result.sensitive_detected, true);
  assert.deepEqual(result.sensitive_findings, ["password"]);
  const unsafe = supportParseVisionAnalysis('{"description":"Screenshot","visible_text":"","sensitive_detected":true,"sensitive_findings":["password=NeverEchoThisSecret123"]}');
  assert.deepEqual(unsafe.sensitive_findings, []);
  assert.equal(unsafe.sensitive_detected, true);
  const categoryOnly = supportParseVisionAnalysis('{"description":"Document image","visible_text":"","sensitive_findings":["api_key"]}');
  assert.equal(categoryOnly.sensitive_detected, true);
});

test("attachment pipeline uses Cloudflare AI conversion and blocks sensitive content before storage", () => {
  const source = readFileSync(new URL("./index.js", import.meta.url), "utf8");
  const start = source.indexOf("async function supportAttachment(request,env)");
  const end = source.indexOf("async function supportUserAttachment", start);
  const upload = source.slice(start, end);
  assert.ok(upload.indexOf("supportVisionAnalysis(env,bytes,file.type)") < upload.indexOf("env.R2.put(key,bytes"));
  assert.ok(upload.includes("supportConvertWithWorkersAI(env,safe,bytes,file.type)"));
  assert.ok(source.includes("env.AI.toMarkdown"));
  assert.ok(upload.includes("if(sensitiveFindings.length)"));
  assert.ok(upload.includes("I have not stored the attachment"));
  assert.ok(upload.includes("supportAiReply(env,context,history,analysisPrompt)"));
});


test("unreadable images, PDFs and Office files are blocked before R2 storage", () => {
  const source = readFileSync(new URL("./index.js", import.meta.url), "utf8");
  const start = source.indexOf("async function supportAttachment(request,env)");
  const end = source.indexOf("async function supportUserAttachment", start);
  const upload = source.slice(start, end);
  assert.ok(upload.includes("!description&&!visibleText"));
  assert.ok(upload.includes("!extractedText)return blockUnreadable"));
  assert.ok(upload.includes("blockUnreadable"));
  assert.ok(upload.indexOf("blockUnreadable") < upload.indexOf("env.R2.put(key,bytes"));
});


test("Cloudflare Markdown conversion results are normalized from binding response shapes", () => {
  assert.deepEqual(supportMarkdownConversionText([{name:"scan.pdf",format:"markdown",data:"# Extracted PDF text"}]), {text:"# Extracted PDF text",error:"",format:"markdown"});
  assert.deepEqual(supportMarkdownConversionText({result:[{name:"report.docx",format:"text",data:"Report contents"}]}), {text:"Report contents",error:"",format:"text"});
  assert.equal(supportMarkdownConversionText([{format:"error",error:"Unsupported file"}]).text, "");
});

test("Cloudflare Workers AI document conversion is used for PDF, image and Office files", () => {
  const source = readFileSync(new URL("./index.js", import.meta.url), "utf8");
  assert.ok(source.includes("env.AI.toMarkdown"));
  assert.ok(source.includes("conversionOptions:{output:{format:\"markdown\"},pdf:{metadata:false}}"));
  const start = source.indexOf("async function supportAttachment(request,env)");
  const end = source.indexOf("async function supportUserAttachment", start);
  const upload = source.slice(start, end);
  assert.ok(upload.indexOf("supportConvertWithWorkersAI(env,safe,bytes,file.type)") < upload.indexOf("env.R2.put(key,bytes"));
});


test("OpenRouter PDF parsing is available as a fallback after Cloudflare AI conversion", () => {
  const source = readFileSync(new URL("./index.js", import.meta.url), "utf8");
  const start = source.indexOf("async function supportConvertWithWorkersAI");
  const end = source.indexOf("async function supportAttachment", start);
  const converter = source.slice(start, end);
  assert.ok(converter.indexOf("env.AI.toMarkdown") < converter.indexOf("env.OPENROUTER_API_KEY"));
  assert.ok(converter.includes('type:"file"'));
  assert.ok(converter.includes("file_data:dataUrl"));
  assert.ok(converter.includes('id:"file-parser"'));
});


test("general knowledge is allowed without overriding ProLink-first support", () => {
  const source = readFileSync(new URL("./index.js", import.meta.url), "utf8");
  assert.ok(source.includes("WIDE GENERAL KNOWLEDGE WITH PROLINK-FIRST PRIORITY"));
  assert.ok(source.includes("Answer safe general-knowledge questions across ordinary subjects directly"));
  assert.ok(source.includes("PRIMARY ROLE — PROLINK APP ADMINISTRATOR AND NAVIGATION GUIDE"));
  assert.ok(!source.includes("STRICT PROLINK-ONLY SERVICE SCOPE"));
  assert.ok(!source.includes("OFF-TOPIC AND NON-BUSINESS QUESTIONS"));
});

test("attachments are analysed automatically even when the user does not add a question", () => {
  const source = readFileSync(new URL("./index.js", import.meta.url), "utf8");
  assert.ok(source.includes("immediately tell them what it contains in a concise, accurate summary"));
  assert.ok(source.includes("supportAiReply(env,context,history,analysisPrompt)"));
});


test("Cloudflare AI toMarkdown receives the uploaded file as a named Blob", async () => {
  let captured = null;
  const env = { AI: { toMarkdown: async (files, options) => {
    captured = { files, options };
    return [{ name: files[0].name, format: "markdown", data: "# Extracted contents" }];
  } } };
  const result = await supportConvertWithWorkersAI(env, "sample.pdf", new Uint8Array([1, 2, 3]).buffer, "application/pdf");
  assert.equal(result.text, "# Extracted contents");
  assert.equal(captured.files[0].name, "sample.pdf");
  assert.equal(captured.files[0].blob.type, "application/pdf");
  assert.deepEqual(captured.options.conversionOptions.output, { format: "markdown" });
  assert.deepEqual(captured.options.conversionOptions.pdf, { metadata: false });
});


test("ProLink uses the stronger multilingual Cloudflare GLM-4.7 Flash model as its primary text brain", () => {
  const source = readFileSync(new URL("./index.js", import.meta.url), "utf8");
  assert.ok(source.includes('const PROLINK_SUPPORT_TEXT_MODEL="@cf/zai-org/glm-4.7-flash"'));
  assert.ok(source.includes('const PROLINK_SUPPORT_VISION_MODEL="@cf/meta/llama-3.2-11b-vision-instruct"'));
});
