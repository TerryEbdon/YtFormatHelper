package net.ebdon.ytformathelper

import org.junit.jupiter.api.Test
import groovy.transform.TypeChecked

/**
 * Test YtFormatHelper
 */
@TypeChecked
class YtFormatHelperTest {
  @Test
  void resetDiscardsFormats() {
    final YtFormatHelper app = new YtFormatHelper()
    app.audioFormats = ['January','February','March',]
    app.videoFormats = ['autumn','summer','winter',]
    app.reset()
    assert app.audioFormats.empty
    assert app.videoFormats.empty
  }
}
