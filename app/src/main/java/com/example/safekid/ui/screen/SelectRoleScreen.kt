package com.example.safekid.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.safekid.R
import com.example.safekid.ui.theme.SafeKidTheme

@Composable
fun SelectRoleScreen(
    onClickParent: (String) -> Unit,
    onClickChild: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column (
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = { onClickParent("parent") },
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.teal_700))
        ) {
            Text(
                text = "Login sebagai Orang Tua",
                color = Color(0xfff9f7ff),
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedButton (
            onClick = { onClickChild("child") },
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(width=2.dp, color = colorResource(R.color.teal_700))
        ) {
            Text(
                text = "Login sebagai Anak",
                color = Color(0xff006e65),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectRoleScreenPreview() {
    SafeKidTheme {
        SelectRoleScreen(
            onClickParent = {},
            onClickChild = {},
            onBack = {}
        )
    }
}