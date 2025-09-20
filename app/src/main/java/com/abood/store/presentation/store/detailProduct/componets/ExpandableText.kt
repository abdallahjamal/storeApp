package com.abood.store.presentation.store.detailProduct.componets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.abood.store.R


@Composable
fun ExpandableText(
    text: String,
    modifier: Modifier = Modifier,
    minimizedMaxLines: Int = 3,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    var expanded by remember { mutableStateOf(false) }



    val textLayoutResultState = remember { mutableStateOf<androidx.compose.ui.text.TextLayoutResult?>(null) }


    val canExpand = textLayoutResultState.value?.didOverflowHeight ?: false

    Column(modifier = modifier) {
        Text(
            text = text,
            fontSize = 14.sp,
            color = color,
            maxLines = if (expanded) Int.MAX_VALUE else minimizedMaxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { textLayoutResultState.value = it } // تحديث نتيجة قياس النص
        )

        // عرض "More" فقط إذا لم يكن موسعًا وكان يمكن توسيعه
        if (!expanded && canExpand) {
            val toggleText = stringResource(R.string.more)
            val toggleColor = MaterialTheme.colorScheme.primary // لون "More"

            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = toggleColor, fontWeight = FontWeight.Bold)) {
                        append(toggleText)
                    }
                },
                modifier = Modifier.clickable { expanded = true },
                fontSize = 14.sp
            )
        }
        // عرض "Less" فقط إذا كان موسعًا و كان في الأصل يمكن توسيعه
        else if (expanded && canExpand) {
            val toggleText = "Less"
            val toggleColor = MaterialTheme.colorScheme.primary
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = toggleColor, fontWeight = FontWeight.Bold)) {
                        append(toggleText)
                    }
                },
                modifier = Modifier.clickable {
                    expanded = false
                    textLayoutResultState.value = null
                },
                fontSize = 14.sp
            )
        }

    }
}
