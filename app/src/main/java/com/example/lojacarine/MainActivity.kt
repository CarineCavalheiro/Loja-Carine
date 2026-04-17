package com.example.lojacarine

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.lojacarine.ui.theme.*
import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// 1. Modelo de Dados
data class ProdutoMake(
    val id: Int,
    @SerializedName("name") val nome: String,
    @SerializedName("price") val preco: String?,
    @SerializedName("category") val categoria: String?,
    @SerializedName("image_link") val urlImagem: String?
)

// 2. Interface da API
interface LojaApi {
    @GET("products.json?product_type=lipstick")
    suspend fun getProdutos(): List<ProdutoMake>
}

// 3. Retrofit
object RetrofitInstance {
    private const val BASE_URL = "https://makeup-api.herokuapp.com/api/v1/"
    val api: LojaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LojaApi::class.java)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LojaCarineTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    TelaLojaCarine()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaLojaCarine() {
    var listaProdutos by remember { mutableStateOf(listOf<ProdutoMake>()) }
    var carregando by remember { mutableStateOf(true) }
    var erroMensagem by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitInstance.api.getProdutos()
            // Filtramos apenas os que possuem link de imagem para não aparecer vazio
            listaProdutos = response.filter { !it.urlImagem.isNull(blank = true) }.take(30)
            carregando = false
        } catch (e: Exception) {
            erroMensagem = "Erro: ${e.localizedMessage}"
            carregando = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("LOJA CARINE", fontWeight = FontWeight.ExtraBold, color = TextoCor) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = RosaPrincipal)
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            if (carregando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = RosaPrincipal)
            } else if (erroMensagem != null) {
                Text(text = erroMensagem!!, modifier = Modifier.align(Alignment.Center))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(listaProdutos) { produto ->
                        CardProduto(produto)
                    }
                }
            }
        }
    }
}

@Composable
fun CardProduto(produto: ProdutoMake) {
    Card(
        modifier = Modifier.padding(8.dp).fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrancoPuro),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp) // Aumentei um pouco para a foto aparecer melhor
                    .background(RosaClaro),
                contentAlignment = Alignment.Center
            ) {
                // Imagem Real da API
                AsyncImage(
                    model = produto.urlImagem,
                    contentDescription = produto.nome,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop // Crop faz a imagem preencher todo o espaço
                )

                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                    tint = RosaPrincipal
                )
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = (produto.categoria ?: "BATOM").uppercase(), fontSize = 10.sp, color = Color.Gray)
                Text(text = produto.nome, fontWeight = FontWeight.Bold, color = TextoCor, maxLines = 1, fontSize = 14.sp)
                Text(text = "R$ ${produto.preco}", color = DouradoLuxo, fontWeight = FontWeight.Black)

                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RosaPrincipal),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("COMPRAR", fontSize = 11.sp)
                }
            }
        }
    }
}

// Extensão simples para limpar links vazios
fun String?.isNull(blank: Boolean): Boolean = this == null || (blank && this.isBlank())