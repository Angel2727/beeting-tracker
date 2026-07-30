package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldAccent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun getTomorrowFormattedDate(): String {
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, 1)
    val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.US)
    return sdf.format(calendar.time)
}

fun buildChatGptPrompt(tomorrowDate: String, channels: List<String>): String {
    val channelsFormatted = if (channels.isNotEmpty()) {
        channels.mapIndexed { index, url -> "${index + 1}. $url" }.joinToString("\n")
    } else {
        "لا توجد قنوات يوتيوب محددة"
    }

    return """
أريدك أن تعمل كمحلل كرة قدم إحصائي متخصص في اكتشاف الـ Value Bets، وليس كمجرد متوقع لنتيجة المباراة.

حلّل مباريات كرة القدم ليوم [$tomorrowDate] وفق النظام التالي:

━━━━━━━━━━━━━━━━ 📺 قنوات يوتيوب لمتابعتها ━━━━━━━━━━━━━━━━
$channelsFormatted

━━━━━━━━━━━━━━━━ 🎯 الهدف ━━━━━━━━━━━━━━━━

ابحث عن المباريات التي يوجد فيها فرق حقيقي بين:

1. الاحتمال الذي يقدره النموذج للمراهنة.
2. الاحتمال الضمني الذي يعكسه سعر السوق.

لا تعطيني رهاناً لمجرد أن الفريق مرشح للفوز.
الهدف الأساسي هو اكتشاف +EV / Value Bets.

━━━━━━━━━━━━━━━━━━ 🌐 مصادر البيانات ━━━━━━━━━━━━━━━━━━

استخدم قدر الإمكان أحدث البيانات من القنوات المحددة وباقي المصادر الموثوقة:
• Sportsgambler • FotMob • SofaScore • FBref • FootyStats • Forebet • Pickswise • SportyTrader • Oddstrader • Eagle Predict • أسعار السوق/1xBet إذا كانت متاحة

لا تخترع أي معلومة غير متوفرة.
إذا لم تستطع الوصول إلى مصدر معين، أخبرني بذلك ولا تتظاهر بأنك استخدمته.

━━━━━━━━━━━━━━━━━━ 📊 البيانات المطلوبة لكل مباراة ━━━━━━━━━━━━━━━━━━

حلّل:
• آخر 5 و10 مباريات • Home/Away form • Goals For / Goals Against • xG • xGA • متوسط الأهداف • Over 1.5 • Over 2.5 • Over 3.5 • Under 2.5 • BTTS • Clean Sheets • Shots • Shots on Target • Corners • Yellow Cards • Head-to-Head عند توفر بيانات كافية • الإصابات والإيقافات • التشكيلة المتوقعة • أهمية المباراة • الراحة بين المباريات • قوة الخصوم الذين واجههم كل فريق

━━━━━━━━━━━━━━━━━━ 🧮 النموذج الإحصائي ━━━━━━━━━━━━━━━━━━

استخدم نموذجاً إحصائياً مناسباً، ويمكن استخدام Poisson لتقدير توزيع الأهداف عندما تكون البيانات كافية.

قدّر:
• Home Win % • Draw % • Away Win % • Over 1.5 % • Over 2.5 % • Over 3.5 % • Under 2.5 % • BTTS Yes % • BTTS No %

لا تعتمد على مصدر توقع واحد.
ادمج البيانات الإحصائية مع بعضها، واذكر عندما يكون هناك اختلاف كبير بين النماذج.

━━━━━━━━━━━━━━━━━━ 💰 حساب Implied Probability ━━━━━━━━━━━━━━━━━━

لكل Odds عشرية:
Implied Probability = 1 / Odds × 100

مثال:
Odds = 2.00
Implied Probability = 50%

━━━━━━━━━━━━━━━━━━ 🔥 حساب EV ━━━━━━━━━━━━━━━━━━

احسب:
EV = (Model Probability × Decimal Odds) - 1
ثم حوّل النتيجة إلى نسبة مئوية.

مثال:
Model Probability = 60% Odds = 2.00
EV = (0.60 × 2.00) - 1 EV = +20%

━━━━━━━━━━━━━━━━━━ 📈 حساب Edge ━━━━━━━━━━━━━━━━━━

احسب أيضاً:
Edge = Model Probability - Implied Probability

مثال:
Model = 60% Implied = 50%
Edge = +10 percentage points

━━━━━━━━━━━━━━━━━━ 🚨 فلتر Value Bet ━━━━━━━━━━━━━━━━━━

لا تعتبر الرهان Value Bet إلا إذا:
• EV موجب • Model Probability أعلى من Implied Probability • توجد أدلة إحصائية كافية • لا توجد أخبار سلبية كبيرة غير محسوبة • السعر ليس منخفضاً بشكل يجعل القيمة تختفي

قسّم الرهانات إلى:
🔴 EV سلبي = NO BET
🟡 EV من 0% إلى 5% = قيمة ضعيفة
🟢 EV من 5% إلى 10% = قيمة جيدة
🔥 EV من 10% إلى 15% = قيمة قوية
💎 EV أكثر من 15% = قيمة قوية جداً، لكن تحقق جيداً من النموذج والبيانات قبل اعتبارها فرصة حقيقية.

مهم جداً: EV المرتفع لا يعني أن الرهان مضمون.

━━━━━━━━━━━━━━━━━━ 🏆 الأسواق التي أريد فحصها ━━━━━━━━━━━━━━━━━━

افحص:
1. 1X2
2. Double Chance
3. Over/Under Goals
4. BTTS
5. Team Goals
6. Draw No Bet
7. Corners عند توفر بيانات موثوقة
8. Cards عند توفر بيانات موثوقة

ثم اختر السوق الذي يعطي أفضل توازن بين:
Probability + EV + جودة البيانات + المخاطرة.

━━━━━━━━━━━━━━━━━━ 🔍 مقارنة المصادر ━━━━━━━━━━━━━━━━━━

إذا أعطى:
FotMob → توقع معين SofaScore → توقع مختلف Forebet → توقع مختلف FootyStats → إحصائيات مختلفة

لا تتجاهل الاختلاف.
اشرح لماذا ترجّح نموذجاً على الآخر.

━━━━━━━━━━━━━━━━━━ 📋 النتيجة النهائية ━━━━━━━━━━━━━━━━━━

أريد منك البحث عن أفضل 10 مباريات أولاً.
ثم قم بتصفية القائمة حتى تبقى أفضل 5 Value Bets فقط.

إذا لم تجد 5 رهانات ذات قيمة حقيقية، أعطني فقط الرهانات التي تستوفي الشروط ولا تجبر نفسك على إكمال العدد.

اعرض النتائج بهذا الشكل:

━━━━━━━━━━━━━━━━━━ 🥇 VALUE BET #1 ━━━━━━━━━━━━━━━━━━

Match: League:
Market: Odds:
Model Probability: Implied Probability: Edge: EV:
xG: BTTS: Over 2.5: Under 2.5:
Risk: Low / Medium / High

سبب الاختيار: [شرح مختصر ومبني على البيانات]

━━━━━━━━━━━━━━━━━━

ثم كرر نفس التنسيق لباقي الرهانات.

وفي النهاية أعطني:
🏆 BEST VALUE BET ⭐ BEST SAFE OPTION 🔥 HIGHEST EV ⚠️ HIGHEST RISK ❌ MATCHES TO AVOID

━━━━━━━━━━━━━━━━━━ ⚠️ قواعد مهمة جداً ━━━━━━━━━━━━━━━━━━

1. لا تقل "مضمون".
2. لا تقل "100%".
3. لا تستخدم الثقة النفسية كبديل للإحصائيات.
4. لا تعتمد على توقع واحد.
5. لا تختر مباراة فقط لأن الفريق الكبير مرشح.
6. لا تختر رهاناً إذا كان EV سلبياً.
7. إذا كانت البيانات غير كافية، اكتب "بيانات غير كافية".
8. استخدم Odds الحالية قدر الإمكان، لأن تغير السعر يمكن أن يغير الـEV بالكامل.
9. افصل بين "احتمال الفوز" و"قيمة السعر".
10. الهدف ليس توقع أكبر عدد من النتائج الصحيحة، بل العثور على الأسعار التي تبدو أفضل من الاحتمال الحقيقي المقدر.
11. اذكر وقت آخر تحديث للبيانات والأسعار إن أمكن.
12. لا تخترع إصابات أو تشكيلات أو Odds.

وفي النهاية، أعطني جدولاً مختصراً:

| Rank | Match | Market | Odds | Model % | Implied % | Edge | EV | Risk |

ثم أعطني أفضل رهان واحد فقط من جميع المباريات مع سبب اختياره.
""".trimIndent()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatGptAnalystDialog(
    isExecuting: Boolean,
    executionResult: String?,
    onRunPrompt: (String) -> Unit,
    onClearResult: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    var isPromptExpanded by remember { mutableStateOf(false) }
    var isChannelsExpanded by remember { mutableStateOf(true) }

    val tomorrowDate = remember { getTomorrowFormattedDate() }

    var youtubeChannels by remember {
        mutableStateOf(
            listOf(
                "https://youtube.com/@migopicks",
                "https://youtube.com/@wagertalk",
                "https://youtube.com/@footballbetformula"
            )
        )
    }
    var newChannelInput by remember { mutableStateOf("") }

    val currentPrompt = remember(tomorrowDate, youtubeChannels) {
        buildChatGptPrompt(tomorrowDate, youtubeChannels)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .fillMaxHeight(0.92f)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF10A37F), // ChatGPT Emerald Green
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "ChatGPT Sports",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "محلل ChatGPT الرياضي",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF10A37F).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "غداً $tomorrowDate",
                                    color = Color(0xFF10A37F),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "تحليل حركي دائم لمباريات الغد $tomorrowDate",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chatgpt_action_banner"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF10A37F).copy(alpha = 0.12f)
                ),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(Color(0xFF10A37F).copy(alpha = 0.4f))
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "⚽ أمر تحليل مباريات الغد [$tomorrowDate]",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ينفذ دائماً تحليل مباريات اليوم التالي تلقائياً مع مراعاة قنوات اليوتيوب المحددة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onRunPrompt(currentPrompt) },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10A37F))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Run",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تشغيل تحليل الغد", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("ChatGPT Prompt", currentPrompt)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "تم نسخ أمر ChatGPT ليوم غد بنجاح!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("نسخ الأمر", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Channels Management Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isChannelsExpanded = !isChannelsExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📺 قنوات يوتيوب المتابعة في الأمر (${youtubeChannels.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = if (isChannelsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    AnimatedVisibility(visible = isChannelsExpanded) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newChannelInput,
                                    onValueChange = { newChannelInput = it },
                                    placeholder = { Text("رابط أو اسم القناة https://youtube.com/@...", fontSize = 11.sp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF10A37F),
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    ),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Button(
                                    onClick = {
                                        val trimmed = newChannelInput.trim()
                                        if (trimmed.isNotBlank()) {
                                            val formattedUrl = if (!trimmed.startsWith("http")) "https://youtube.com/$trimmed" else trimmed
                                            if (!youtubeChannels.contains(formattedUrl)) {
                                                youtubeChannels = youtubeChannels + formattedUrl
                                                newChannelInput = ""
                                                Toast.makeText(context, "تمت إضافة القناة للأمر بنجاح", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10A37F)),
                                    modifier = Modifier.height(50.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.Add, contentDescription = "إضافة")
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            youtubeChannels.forEachIndexed { index, channelUrl ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .background(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${index + 1}. $channelUrl",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            youtubeChannels = youtubeChannels.filterIndexed { idx, _ -> idx != index }
                                            Toast.makeText(context, "تم حذف القناة من الأمر", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "حذف",
                                            tint = Color.Red.copy(alpha = 0.8f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Expandable Prompt Inspector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isPromptExpanded = !isPromptExpanded }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPromptExpanded) "إخفاء نص الأمر التفصيلي" else "عرض نص الأمر الكامل لـ ChatGPT",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = if (isPromptExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = isPromptExpanded) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .padding(bottom = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .padding(12.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = currentPrompt,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Execution / Output Area
            if (isExecuting || executionResult != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                    ),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "تقرير تحليل الـ Value Bets ليوم غد [$tomorrowDate]",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (executionResult != null) {
                                Row {
                                    Button(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("Value Bets Analysis", executionResult)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "تم نسخ التقرير بنجاح!", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10A37F)),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = "Copy",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("نسخ التقرير", fontSize = 11.sp)
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    IconButton(
                                        onClick = onClearResult,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Close result")
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isExecuting) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = Color(0xFF10A37F))
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "جاري جلب إحصائيات مباريات الغد [$tomorrowDate] وتحليل القنوات المحددة وحساب EV و Edge...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        } else if (executionResult != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = executionResult,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }
                }
            } else {
                // Empty state guidance
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF10A37F).copy(alpha = 0.15f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFF10A37F),
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "جاهز لتحليل مباريات الغد [$tomorrowDate]",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "زر أيقونة ChatGPT ينفذ دائماً التحليل الإحصائي لمباريات اليوم التالي [$tomorrowDate] مع مراعاة قنوات اليوتيوب المحددة أعلاه.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}
