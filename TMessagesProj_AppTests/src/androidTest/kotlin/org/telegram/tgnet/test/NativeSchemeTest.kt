package org.telegram.tgnet.test

import com.appmattus.kotlinfixture.config.ConfigurationBuilder
import org.junit.Test
import org.telegram.tgnet.ConnectionsManager
import org.telegram.tgnet.model.generated.TlGen_DataJSON
import org.telegram.tgnet.model.generated.TlGen_EmojiStatus
import org.telegram.tgnet.model.generated.TlGen_InputUser
import org.telegram.tgnet.model.generated.TlGen_MessageEntity
import org.telegram.tgnet.model.generated.TlGen_PeerColor
import org.telegram.tgnet.model.generated.TlGen_auth_Authorization
import org.telegram.tgnet.model.generated.TlGen_help_TermsOfService

class NativeSchemeTest : BaseSchemeTest() {
    @Test
    fun test_authReq() {
        // Use concrete entities so the Android test does not need JVM classpath scanning.
        val entities = listOf(
            TlGen_MessageEntity.TL_messageEntityTextUrl(0, 5, "https://example.org"),
            TlGen_MessageEntity.TL_messageEntityBotCommand(0, 5),
            TlGen_MessageEntity.TL_messageEntityEmail(0, 5),
            TlGen_MessageEntity.TL_messageEntityPre(0, 5, "text"),
            TlGen_MessageEntity.TL_messageEntityUnknown(0, 5),
            TlGen_MessageEntity.TL_messageEntityUrl(0, 5),
            TlGen_MessageEntity.TL_messageEntityItalic(0, 5),
            TlGen_MessageEntity.TL_messageEntityMention(0, 5),
            TlGen_MessageEntity.TL_messageEntityMentionName(0, 5, 123L),
            TlGen_MessageEntity.TL_inputMessageEntityMentionName(0, 5, TlGen_InputUser.TL_inputUser(123L, 456L)),
            TlGen_MessageEntity.TL_messageEntityCashtag(0, 5),
            TlGen_MessageEntity.TL_messageEntityBold(0, 5),
            TlGen_MessageEntity.TL_messageEntityHashtag(0, 5),
            TlGen_MessageEntity.TL_messageEntityCode(0, 5),
            TlGen_MessageEntity.TL_messageEntityStrike(0, 5),
            TlGen_MessageEntity.TL_messageEntityBlockquote(false, 0, 5),
            TlGen_MessageEntity.TL_messageEntityUnderline(0, 5),
            TlGen_MessageEntity.TL_messageEntityPhone(0, 5),
        )
        val terms = TlGen_help_TermsOfService.TL_help_termsOfService(
            popup = false,
            id = TlGen_DataJSON.TL_dataJSON("{}"),
            text = "Terms of service",
            entities = emptyList(),
            min_age_confirm = null,
        )
        val termCases = listOf(null, terms) + entities.map { entity ->
            terms.copy(popup = true, entities = listOf(entity), min_age_confirm = 18)
        }
        termCases.forEach { termsOfService ->
            test_TLdeserializeNative(
                TlGen_auth_Authorization.TL_auth_authorizationSignUpRequired(termsOfService),
                ConnectionsManager::native_test_AuthAuthorization,
            )
        }
    }

    @Test
    fun test_auth() {
        val configuration = ConfigurationBuilder().apply {
            filter<TlGen_PeerColor> { filter { it !is TlGen_PeerColor.TL_inputPeerColorCollectible } }
            filter<TlGen_EmojiStatus> { filter { it !is TlGen_EmojiStatus.TL_inputEmojiStatusCollectible } }
        }.build()

        test_TLdeserializeNative(TlGen_auth_Authorization.TL_auth_authorization::class, ConnectionsManager::native_test_AuthAuthorization) { b ->
            b.factory<TlGen_EmojiStatus> {
                @Suppress("DEPRECATION_ERROR")
                fixture.create(TlGen_EmojiStatus::class, configuration) as TlGen_EmojiStatus
            }
            b.factory<TlGen_PeerColor> {
                @Suppress("DEPRECATION_ERROR")
                fixture.create(TlGen_PeerColor::class, configuration) as TlGen_PeerColor
            }
        };
    }
}
