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

  @Test
  void processAudioFormat() {
    final YtFormatHelper app = new YtFormatHelper()
    app.processAudioFormat '[en-76] 7 IPS'
    assert !app.audioFormats.empty
  }

  @Test
  void processVideoFormat() {
    final YtFormatHelper app = new YtFormatHelper()
    app.processVideoFormat 'video only 720p'
    assert !app.videoFormats.empty
  }

  @Test
  void errorIn() {
    final YtFormatHelper app = new YtFormatHelper()
    assert app.errorIn('ERROR')
    assert !app.errorIn('INFO')
  }
}
