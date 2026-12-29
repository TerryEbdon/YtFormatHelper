package net.ebdon.ytformathelper

import org.junit.jupiter.api.Test
class YtFormatHelperTest {
  @Test
  void "application has a greeting"() {
    final YtFormatHelper app = new YtFormatHelper()
    final String result = app.greeting
    assert result
  }
}
