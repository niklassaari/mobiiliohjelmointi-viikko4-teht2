package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.ui.theme.MyApplicationTheme

import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Surface

import androidx.compose.runtime.*


import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth

import kotlin.math.ceil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->


                    Column(
                        modifier = Modifier.padding(innerPadding),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Cost of electricity",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )

                        ElectricityCalculator()
                    }


                    }
                }
            }
        }
    }



@Composable
fun ElectricityCalculator() {
    var consumption by remember { mutableStateOf("") }
    var KWHprice by remember { mutableFloatStateOf(2.5f) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        textfieldConsumption(consumption) { consumption = it }
        priceSlider(KWHprice) { KWHprice = it }
        electricityCostCalc(consumption, KWHprice)
    }
}


@Composable
fun textfieldConsumption(
    consumption: String,
    onValueChange: (String) -> Unit
) {

    // Kulutus kWh
    OutlinedTextField(
        value = consumption,
        onValueChange = onValueChange,
        label = { Text("Consumption in kWh")},
    )
}

@Composable
fun priceSlider (
    KWHprice: Float,
    onValueChange: (Float) -> Unit
) {




    Column (
        modifier = Modifier
            .padding(top = 16.dp)
            .fillMaxWidth(0.9f)
    ) {

        // format sitä varten että Text kentässä arvo näkyisi kahden desimaalin tarkkuudella
        // "turhat" desimaalit karsitaan siis siten pois
        Text("Price (€) / kWh: ${"%.2f".format(KWHprice)}")


        // Korkein hinta Suomessa oli ainakin googlen mukaan n. 235 snt/kWh joten-
        // laitoin max arvoksi tuon 250 snt

        Slider(
            value = KWHprice,
            onValueChange = onValueChange,
            valueRange = 0f..2.5f,

            // Piti laittaa n.s pykälän pienemmäksi koska muuten tuo hinta näkyy jostain syystä väärin
            steps = 249
        )
        Text(text = "${"%.2f".format(KWHprice)}")
    }
}

@Composable
fun electricityCostCalc(consumption: String, KWHprice: Float) {

    var checked by remember { mutableStateOf(true) }

    // consuptionValue muutetaan floatiksi koska OutlineTextField palauttaa Stringin
    val consumptionValue = consumption.toFloatOrNull() ?: 0f

    // Piti kertoa ja jakaa 100, kos ceil taisi kääntää desimaaliarvon lähimpään kokonaislukuun?
    // Tuli sen verran isoja arvoja
    val centPrice = ceil(KWHprice * 100)
    val roundedUpPrice = centPrice / 100



    val electricityCost = consumptionValue * roundedUpPrice

    val vat = electricityCost * 0.10f
    val oldvat = electricityCost * 0.24f

    val electricityCostVat = electricityCost + vat
    val electricityCostOldVat = electricityCost + oldvat

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { checked = it }
        )

        Text("VAT 10%")
    }


    Surface(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(0.5f),
            color = Color.Gray



    ) {
        Text(
            if (checked) {
                "$electricityCostVat"
            } else {
                "$electricityCostOldVat"
            },
            textAlign = TextAlign.Center,
        )
    }
}
