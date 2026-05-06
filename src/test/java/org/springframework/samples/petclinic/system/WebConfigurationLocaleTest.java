package org.springframework.samples.petclinic.system;

import java.util.Locale;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * Integration test for {@link WebConfiguration} locale-switching functionality.
 *
 * <p>
 * Verifies that {@link SessionLocaleResolver} and {@link LocaleChangeInterceptor} are
 * configured correctly and that locale switching via the {@code ?lang} parameter works.
 * </p>
 */
@WebMvcTest(CrashController.class)
@Import(WebConfiguration.class)
@DisabledInAotMode
class WebConfigurationLocaleTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private LocaleResolver localeResolver;

	@Autowired
	private LocaleChangeInterceptor localeChangeInterceptor;

	@Test
	@DisplayName("localeResolver bean is session-based")
	void localeResolverBeanIsSessionBased() {
		// Assert
		assertThat(localeResolver).isInstanceOf(SessionLocaleResolver.class);
	}

	@Test
	@DisplayName("localeChangeInterceptor uses 'lang' param name")
	void localeChangeInterceptorUsesLangParam() {
		// Assert
		assertThat(localeChangeInterceptor.getParamName()).isEqualTo("lang");
	}

	@Test
	@DisplayName("request with ?lang=de sets German locale in session")
	void requestWithLangParamSetsGermanLocale() throws Exception {
		// Arrange
		MockHttpSession session = new MockHttpSession();

		// Act - interceptor stores locale before controller throws
		assertThrows(Exception.class, () -> mockMvc.perform(get("/oups").param("lang", "de").session(session)));

		// Assert - the session locale resolver stores the locale under a well-known key
		Locale sessionLocale = (Locale) session.getAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME);
		assertThat(sessionLocale).isEqualTo(Locale.GERMAN);
	}

	@Test
	@DisplayName("selected locale persists to next request without lang param")
	void selectedLocalePersistsToNextRequest() throws Exception {
		// Arrange - first request sets German locale
		MockHttpSession session = new MockHttpSession();
		assertThrows(Exception.class, () -> mockMvc.perform(get("/oups").param("lang", "de").session(session)));

		// Act - second request omits lang param but reuses same session
		assertThrows(Exception.class, () -> mockMvc.perform(get("/oups").session(session)));

		// Assert - locale is still German in the session
		Locale sessionLocale = (Locale) session.getAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME);
		assertThat(sessionLocale).isEqualTo(Locale.GERMAN);
	}

}
