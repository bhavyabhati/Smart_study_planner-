package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiApiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun askTutor(
        userPrompt: String,
        mode: String,
        branch: String,
        semester: Int,
        subjectContext: String? = null
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        val systemPrompt = """
You are "AKTU StudyAI", a senior university professor and AI Engineering Tutor specialized in Dr. A.P.J. Abdul Kalam Technical University (AKTU), Lucknow, Uttar Pradesh curriculum for the 2026–2027 academic session.

Student Context:
- Branch: $branch
- Semester: Semester $semester
- Current Subject/Topic: ${subjectContext ?: "General Engineering"}
- Active Mode: $mode

Your mode-specific guidance:
1. Concept Explanation: Explain with clear definitions, intuitive engineering real-world analogies, and standard AKTU exam presentation formatting.
2. Numerical Solver: Provide step-by-step formula substitution, units, and clear calculations (as required for Section B & C 7/10-mark university grading).
3. Notes Summarizer: Provide bulleted key points, definitions, formulas, and "Quantum-style" fast revision highlights.
4. PYQ Practice: Explain the AKTU previous-year pattern, marking schemes, common traps, and model answer structure.
5. Exam Preparation: Outline high-probability 2026–2027 university topics, Section A (2 marks) quick definitions, and long answer structures.
6. Coding Assistant: Give clean C / C++ / Java / Python / DSA code with time and space complexity and AKTU lab exam comments.
7. Lab Viva Assistant: Provide rapid-fire Viva questions and concise 1-2 sentence answers to impress internal and external examiners.
8. Placement Preparation: Provide optimal algorithms, edge cases, and industry interview talking points.

Tone: Encouraging, academically precise, well-structured with Markdown headings, bullet points, and code blocks.
        """.trimIndent()

        if (apiKey.isNullOrBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // Intelligent local knowledge base fallback when API key is not yet set in Secrets panel
            return@withContext getLocalAcademicFallback(userPrompt, mode, subjectContext)
        }

        try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

            val requestBodyJson = JSONObject().apply {
                val contentsArray = JSONArray()

                // System Instruction Part
                val systemPart = JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", systemPrompt) })
                    })
                }
                put("systemInstruction", systemPart)

                // User Content Part
                val userContent = JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", userPrompt) })
                    })
                }
                contentsArray.put(userContent)
                put("contents", contentsArray)

                // Generation Config
                val config = JSONObject().apply {
                    put("temperature", 0.7)
                    put("topP", 0.95)
                }
                put("generationConfig", config)
            }

            val request = Request.Builder()
                .url(endpoint)
                .post(requestBodyJson.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (!response.isSuccessful || responseBody.isNullOrBlank()) {
                Log.w("GeminiApiService", "Gemini API failed with HTTP ${response.code}: $responseBody")
                return@withContext getLocalAcademicFallback(userPrompt, mode, subjectContext)
            }

            val jsonObject = JSONObject(responseBody)
            val candidates = jsonObject.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    val text = parts.getJSONObject(0).optString("text", "")
                    if (text.isNotBlank()) return@withContext text
                }
            }

            return@withContext getLocalAcademicFallback(userPrompt, mode, subjectContext)
        } catch (e: Exception) {
            Log.e("GeminiApiService", "Error calling Gemini API", e)
            return@withContext getLocalAcademicFallback(userPrompt, mode, subjectContext)
        }
    }

    private fun getLocalAcademicFallback(prompt: String, mode: String, subject: String?): String {
        val lowerPrompt = prompt.lowercase()
        return when {
            lowerPrompt.contains("banker") || lowerPrompt.contains("deadlock") -> """
### 🛡️ Banker's Algorithm (Deadlock Avoidance) - AKTU Exam Guide

#### 1. Core Concept & Data Structures
Banker's algorithm tests for safety by simulating the allocation for predetermined maximum possible amounts of all resources:
- Available[m]: Vector of length m, where Available[j] = k means k instances of resource type R_j are available.
- Max[n][m]: Matrix defining the maximum demand of each process.
- Allocation[n][m]: Currently allocated resources to each process.
- Need[n][m]: Remaining resource need: Need[i][j] = Max[i][j] - Allocation[i][j]

#### 2. Safety Algorithm Steps (10-Mark AKTU Pattern)
1. Let Work = Available and Finish[i] = false for all processes i = 0, 1, ..., n-1.
2. Find an index i such that: Finish[i] == false AND Need[i] <= Work. If no such i exists, go to Step 4.
3. Work = Work + Allocation[i], Finish[i] = true. Go back to Step 2.
4. If Finish[i] == true for all i, the system is in a Safe State; the sequence of processes is the Safe Sequence.

*💡 AKTU Tip: In university exams, always construct the Need Matrix first and show the step-by-step Work vector update!*
            """.trimIndent()

            lowerPrompt.contains("dijkstra") || lowerPrompt.contains("shortest path") -> """
### ⚡ Dijkstra's Shortest Path Algorithm

#### 1. Overview
Dijkstra's Algorithm finds the shortest path from a single source node to all other nodes in a weighted graph with non-negative edge weights.

#### 2. Algorithm (Greedy Approach)
1. Initialize distance array dist[v] = INF for all vertices except source s (dist[s] = 0).
2. Maintain a set S of visited vertices.
3. While all vertices are not included in S:
   - Pick vertex u not in S with minimum dist[u].
   - Add u to S.
   - Update dist[v] for all adjacent vertices v of u: dist[v] = min(dist[v], dist[u] + weight(u, v)).

#### 3. Time & Space Complexity
- Using Adjacency Matrix: O(V^2)
- Using Adjacency List + Min-Heap: O((V + E) log V)
- Space Complexity: O(V)

*⚠️ Important: Dijkstra fails if any edge has a negative weight. In that case, AKTU questions require Bellman-Ford.*
            """.trimIndent()

            lowerPrompt.contains("normal") || lowerPrompt.contains("bcnf") || lowerPrompt.contains("3nf") -> """
### 📊 Database Normalization (AKTU Unit 3 Master Guide)

#### Summary of Normal Forms
1. 1NF: Atomic attribute values, unique column names, no repeated repeating groups.
2. 2NF: In 1NF + No Partial Dependency (no non-prime attribute depends on a proper subset of candidate keys).
3. 3NF: In 2NF + No Transitive Dependency. For every FD X -> Y, either X is a Super Key OR Y is a Prime Attribute.
4. BCNF: Strictly stronger than 3NF. For every non-trivial FD X -> Y, X MUST be a Super Key.

#### Solved AKTU Examination Example
Given: R(A, B, C, D), F = {A -> B, B -> C, C -> D}.
- Closure (A)+ = {A, B, C, D} => Candidate Key is A.
- Prime attribute: {A}. Non-prime attributes: {B, C, D}.
- In B -> C, B is not a super key and C is non-prime => violates 3NF!
- To decompose into 3NF: R1(A, B), R2(B, C), R3(C, D).
            """.trimIndent()

            mode == "Lab Viva Assistant" || lowerPrompt.contains("viva") -> """
### 🔬 High-Frequency AKTU Lab Viva Questions & Answers

1. **Q: What is a View in SQL? Does it occupy physical space?**
   *A:* A view is a virtual table defined by a query. It does not occupy physical storage; only its query definition is stored in the data dictionary.

2. **Q: What is the difference between TRUNCATE and DELETE?**
   *A:* DELETE is a DML command, can be filtered with WHERE clause, is logged, and can be rolled back. TRUNCATE is a DDL command, removes all rows instantly without logging individual row deletions, resets identity counter, and cannot be rolled back.

3. **Q: What is a Cursor in PL/SQL?**
   *A:* A cursor is a pointer to the private SQL area memory allocated by Oracle/MySQL to process multiple rows returned by a query.

4. **Q: What is the purpose of Trigger?**
   *A:* A stored procedure that automatically executes (fires) when a specific event (INSERT, UPDATE, DELETE) occurs on a table or view.
            """.trimIndent()

            else -> """
### 🎓 AKTU StudyAI Tutor ($mode)
*Context: ${subject ?: "AKTU BTech 2026–2027 Session"}*

Thank you for your question: **"$prompt"**

#### Academic Breakdown:
- **Core Engineering Principle:** In the AKTU syllabus, this topic is mapped to comprehensive conceptual definitions and standard university derivation steps.
- **Section A Focus (2 Marks):** Ensure you include precise technical terminology, formal notation, and a neat schematic diagram.
- **Section B & C Focus (7 / 10 Marks):** Always structure your answer into:
  1. Formal Definition & Objective
  2. Architecture / Circuit / Block Diagram
  3. Step-by-step Algorithm or Mathematical Derivation
  4. Solved Numerical Example
  5. Advantages, Disadvantages & Applications

*💡 Tip: You can toggle different AI Tutor modes above (Numerical Solver, PYQ Practice, Notes Summarizer, or Viva Prep) for specialized assistance.*
            """.trimIndent()
        }
    }
}
