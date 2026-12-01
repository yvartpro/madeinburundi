package bi.mib.madeinburundi.data

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * The API serializes decimal values (prices) as JSON strings, e.g. "45000.00".
 */
object DecimalStringSerializer : KSerializer<Double> {
	override val descriptor: SerialDescriptor =
		PrimitiveSerialDescriptor("DecimalString", PrimitiveKind.STRING)

	override fun deserialize(decoder: Decoder): Double =
		decoder.decodeString().toDoubleOrNull() ?: 0.0

	override fun serialize(encoder: Encoder, value: Double) {
		encoder.encodeString(value.toString())
	}
}

@Serializable
data class Product(
	val id: Int,
	val name: String,
	val slug: String = "",
	val sku: String = "",
	val description: String = "",
	val unit: String? = null,
	@SerialName("minimum_order_quantity") val minimumOrderQuantity: Int = 1,
	@SerialName("price_bif")
	@Serializable(with = DecimalStringSerializer::class)
	val price: Double = 0.0,
	val image: String? = null,
	val images: List<ProductImage> = emptyList(),
	@SerialName("is_featured") val isFeatured: Boolean = false,
	@SerialName("is_active") val isActive: Boolean = true,
	@SerialName("manufacturer") val manufacturerId: Int = 0,
	@SerialName("manufacturer_name") val companyName: String = "",
	@SerialName("category") val categoryId: Int = 0,
	@SerialName("category_name") val category: String = "",
	@SerialName("created_at") val createdAt: String? = null
) {
	/** First available image: the dedicated image field, then the gallery. */
	val imageUrl: String?
		get() = image ?: images.firstOrNull { it.isPrimary }?.image ?: images.firstOrNull()?.image
}

@Serializable
data class ProductImage(
	val id: Int,
	val image: String,
	@SerialName("is_primary") val isPrimary: Boolean = false
)

@Serializable
data class Manufacturer(
	val id: Int,
	val name: String,
	val slug: String = "",
	val description: String = "",
	val logo: String? = null,
	val location: String = "",
	val phone: String = "",
	val email: String = "",
	val sector: String = "",
	val certifications: String = "",
	@SerialName("is_verified") val isVerified: Boolean = false,
	@SerialName("is_active") val isActive: Boolean = true
)

@Serializable
data class Category(
	val id: Int,
	val name: String,
	val slug: String = "",
	val description: String = ""
)

@Serializable
data class UserRegister(
	@SerialName("full_name") val fullName: String,
	@SerialName("phone_number") val phoneNumber: String,
	val password: String
)

@Serializable
data class UserLogin(
	@SerialName("phone_number") val phoneNumber: String,
	val password: String
)

@Serializable
data class GoogleAuthRequest(
	@SerialName("id_token") val idToken: String
)

@Serializable
data class Token(
	val access: String,
	val refresh: String
)
