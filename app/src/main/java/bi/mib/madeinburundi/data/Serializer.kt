package bi.mib.madeinburundi.data

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/** API serializes decimal values (prices) as JSON strings, e.g. "45000.00". */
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
data class Address(
	val id: Int = 0,
	val label: String = "",
	@SerialName("recipient_name") val recipientName: String = "",
	@SerialName("phone_number") val phoneNumber: String = "",
	val province: String = "",
	val commune: String = "",
	val zone: String = "",
	val colline: String = "",
	val details: String = "",
	@SerialName("is_default") val isDefault: Boolean = false
)

@Serializable
data class AddressRequest(
	val label: String,
	@SerialName("recipient_name") val recipientName: String,
	@SerialName("phone_number") val phoneNumber: String,
	val province: String,
	val commune: String,
	val zone: String,
	val colline: String,
	val details: String = "",
	@SerialName("is_default") val isDefault: Boolean = false
)

@Serializable
data class OrderItem(
	val id: Int = 0,
	@SerialName("product_name") val productName: String = "",
	@SerialName("manufacturer_name") val manufacturerName: String = "",
	val quantity: Int = 0,
	@SerialName("unit_price") val unitPrice: String = "0",
	@SerialName("total_price") val totalPrice: String = "0",
	val order: Int = 0,
	val product: Int = 0
)

@Serializable
data class Order(
	val id: Int = 0,
	val items: List<OrderItem> = emptyList(),
	@SerialName("order_number") val orderNumber: String = "",
	val subtotal: String = "0",
	@SerialName("delivery_fee") val deliveryFee: String = "0",
	val discount: String = "0",
	@SerialName("total_amount") val totalAmount: String = "0",
	@SerialName("payment_method") val paymentMethod: String = "",
	@SerialName("payment_status") val paymentStatus: String = "",
	val status: String = "",
	@SerialName("customer_notes") val customerNotes: String = "",
	@SerialName("created_at") val createdAt: String = "",
	val client: Int = 0,
	@SerialName("delivery_address") val deliveryAddress: Int = 0
)

@Serializable
data class CreateOrderItem(
	@SerialName("product_id") val productId: Int,
	val quantity: Int
)

@Serializable
data class CreateOrderRequest(
	@SerialName("address_id") val addressId: Int,
	val items: List<CreateOrderItem>,
	@SerialName("customer_notes") val customerNotes: String = ""
)

// Auth — exact API payloads
@Serializable
data class GoogleAuthRequest(
	@SerialName("id_token") val idToken: String
)

/** User object returned by /auth/google/ and nested inside /profile/. */
@Serializable
data class AuthUser(
	val id: Int = 0,
	val email: String = "",
	@SerialName("first_name") val firstName: String = "",
	@SerialName("last_name") val lastName: String = "",
	@SerialName("phone_number") val phoneNumber: String = "",
	@SerialName("profile_picture") val profilePicture: String? = null
)

/** POST /auth/google/ response: { token, user }. */
@Serializable
data class GoogleAuthResponse(
	val token: String = "",
	val user: AuthUser = AuthUser()
)

/** GET/PATCH /profile/ response: { id, user, client_type, business_* , tax_number }. */
@Serializable
data class CustomerProfile(
	val id: Int = 0,
	val user: AuthUser = AuthUser(),
	@SerialName("client_type") val clientType: String = "INDIVIDUAL",
	@SerialName("business_name") val businessName: String = "",
	@SerialName("business_registration") val businessRegistration: String = "",
	@SerialName("tax_number") val taxNumber: String = ""
)

typealias Profile = CustomerProfile

/** PATCH /profile/ request body. */
@Serializable
data class ProfileUpdateRequest(
	@SerialName("phone_number") val phoneNumber: String = "",
	@SerialName("first_name") val firstName: String = "",
	@SerialName("last_name") val lastName: String = "",
	@SerialName("client_type") val clientType: String = "INDIVIDUAL",
	@SerialName("business_name") val businessName: String = "",
	@SerialName("business_registration") val businessRegistration: String = "",
	@SerialName("tax_number") val taxNumber: String = ""
) {
	companion object {
		fun from(profile: CustomerProfile) = ProfileUpdateRequest(
			phoneNumber = profile.user.phoneNumber,
			firstName = profile.user.firstName,
			lastName = profile.user.lastName,
			clientType = profile.clientType,
			businessName = profile.businessName,
			businessRegistration = profile.businessRegistration,
			taxNumber = profile.taxNumber
		)
	}
}

// Legacy auth models kept for older screens
@Serializable
data class TokenResponse(
	val access: String = "",
	val refresh: String = ""
)

@Serializable
data class User(
	val id: Int = 0,
	val email: String = "",
	@SerialName("full_name") val fullName: String = "",
	@SerialName("phone_number") val phoneNumber: String = "",
	val avatar: String? = null
)

// Legacy - keep for existing code compatibility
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
data class Token(
	val access: String = "",
	val refresh: String = ""
)
