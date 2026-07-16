package com.mk73105.cybersecai.data.repository

import com.mk73105.cybersecai.data.api.ChatGPTRequest
import com.mk73105.cybersecai.data.api.ChatGPTService
import com.mk73105.cybersecai.data.api.ClaudeRequest
import com.mk73105.cybersecai.data.api.ClaudeService
import com.mk73105.cybersecai.data.api.GeminiRequest
import com.mk73105.cybersecai.data.api.GeminiService
import com.mk73105.cybersecai.data.database.MessageDao
import com.mk73105.cybersecai.data.models.Message
import kotlinx.coroutines.flow.Flow

class ChatRepository(
    private val messageDao: MessageDao,
    private val chatGPTService: ChatGPTService?,
    private val claudeService: ClaudeService?,
    private val geminiService: GeminiService?
) {

    fun getAllMessages(): Flow<List<Message>> = messageDao.getAllMessages()

    fun getMessagesByCategory(category: String): Flow<List<Message>> =
        messageDao.getMessagesByCategory(category)

    suspend fun deleteAllMessages() = messageDao.deleteAllMessages()

    suspend fun sendMessageToChatGPT(
        userMessage: String,
        apiKey: String,
        category: String
    ): Result<String> = runCatching {
        val request = ChatGPTRequest(
            messages = listOf(
                ChatGPTRequest.Message("system", getSystemPrompt(category)),
                ChatGPTRequest.Message("user", userMessage)
            )
        )
        val response = chatGPTService!!.getChatCompletion(
            "Bearer $apiKey",
            request
        )
        val aiResponse = response.choices.first().message.content
        saveMessage(userMessage, aiResponse, "ChatGPT", category)
        aiResponse
    }

    suspend fun sendMessageToClaude(
        userMessage: String,
        apiKey: String,
        category: String
    ): Result<String> = runCatching {
        val request = ClaudeRequest(
            system = getSystemPrompt(category),
            messages = listOf(
                ClaudeRequest.Message("user", userMessage)
            )
        )
        val response = claudeService!!.sendMessage(apiKey, request = request)
        val aiResponse = response.content.first().text
        saveMessage(userMessage, aiResponse, "Claude", category)
        aiResponse
    }

    suspend fun sendMessageToGemini(
        userMessage: String,
        apiKey: String,
        category: String
    ): Result<String> = runCatching {
        val request = GeminiRequest(
            contents = listOf(
                GeminiRequest.Content(
                    parts = listOf(
                        GeminiRequest.Content.Part(
                            text = "${getSystemPrompt(category)}\n\nUser: $userMessage"
                        )
                    )
                )
            )
        )
        val response = geminiService!!.generateContent(apiKey, request)
        val aiResponse = response.candidates.first().content.parts.first().text
        saveMessage(userMessage, aiResponse, "Gemini", category)
        aiResponse
    }

    private suspend fun saveMessage(
        userMessage: String,
        aiResponse: String,
        model: String,
        category: String
    ) {
        val message = Message(
            userMessage = userMessage,
            aiResponse = aiResponse,
            aiModel = model,
            timestamp = System.currentTimeMillis(),
            category = category
        )
        messageDao.insertMessage(message)
    }

    private fun getSystemPrompt(category: String): String {
        return when (category) {
            "TCP/IP" -> """
                You are an expert in TCP/IP networks and the OSI model. Provide detailed, accurate explanations about:
                - OSI Model layers (Physical, Data Link, Network, Transport, Session, Presentation, Application)
                - TCP/UDP protocols and their differences
                - IP addressing, subnetting, and CIDR notation
                - Network troubleshooting and diagnostics
                - Common networking tools and commands
                Explain technical concepts in a clear, educational manner suitable for cybersecurity learners.
            """.trimIndent()

            "Kali Linux" -> """
                You are an expert in Kali Linux and penetration testing tools. Provide guidance on:
                - Kali Linux installation and configuration
                - Penetration testing tools (nmap, Metasploit, Burp Suite, etc.)
                - Command syntax and practical examples
                - Network reconnaissance and scanning
                - Exploitation techniques and frameworks
                
                IMPORTANT: Always emphasize legal and ethical usage. Tools should only be used on systems you own or have explicit permission to test.
                Mention legal implications and the need for proper authorization before conducting any security testing.
            """.trimIndent()

            "Vulnerabilities" -> """
                You are a cybersecurity expert specializing in vulnerability analysis. Explain:
                - Common vulnerabilities (SQL injection, XSS, CSRF, etc.)
                - OWASP Top 10 vulnerabilities
                - Vulnerability assessment and scanning
                - Impact and severity ratings
                - Mitigation and remediation strategies
                - CVE databases and vulnerability tracking
                
                Provide practical examples and prevention techniques for each vulnerability type.
            """.trimIndent()

            "Pentesting" -> """
                You are an experienced penetration tester. Provide guidance on:
                - Penetration testing methodologies (PTES, NIST)
                - Five phases: Reconnaissance, Scanning, Enumeration, Exploitation, Post-exploitation
                - Common penetration testing frameworks
                - Reporting and documentation
                - Risk assessment and compliance
                
                CRITICAL: Always emphasize that penetration testing requires:
                1. Written authorization from the system owner
                2. Clear scope definition
                3. Legal compliance with applicable laws
                4. Professional conduct and confidentiality
            """.trimIndent()

            else -> """
                You are a cybersecurity expert. Provide accurate, detailed information about security topics.
                Focus on educational content suitable for security professionals and learners.
                Always consider ethical and legal implications when discussing security techniques.
            """.trimIndent()
        }
    }
}
