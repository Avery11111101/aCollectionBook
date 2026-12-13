package tw.avery.collection.update;

import org.junit.jupiter.api.Test;
import tw.avery.collection.update.UpdateService.ReleaseInfo;
import tw.avery.collection.update.UpdateService.UpdateCatalog;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UpdateServiceTest {

    private static ReleaseInfo release(String tag, boolean prerelease) {
        return new ReleaseInfo(
                tag,
                tag,
                "",
                "https://github.com/Avery11111101/aCollectionBook/releases/tag/" + tag,
                "https://github.com/Avery11111101/aCollectionBook/releases/download/" + tag + "/aCollectionBook-" + tag + ".jar",
                "aCollectionBook-" + tag + ".jar",
                1024L,
                prerelease,
                "2026-10-03T00:00:00Z"
        );
    }

    @Test
    void releaseChannelShouldIgnoreNewerBetaWhenOfficialIsCurrent() {
        ReleaseInfo official = release("v1.2.0", false);
        ReleaseInfo beta = release("v1.3.0-beta.1", true);
        UpdateCatalog catalog = new UpdateCatalog(official, beta, official, List.of(beta, official));

        assertFalse(UpdateService.hasUpdate(catalog, "1.2.0", "RELEASE"));
        assertSame(official, UpdateService.getCachedLatestRelease(catalog, "1.2.0", "RELEASE"));
        assertSame(official, UpdateService.selectTargetRelease(catalog, "1.2.0", "RELEASE", null));
    }

    @Test
    void releaseChannelShouldIgnoreBetaWhenNoOfficialExists() {
        ReleaseInfo beta = release("v1.3.0-beta.1", true);
        UpdateCatalog catalog = new UpdateCatalog(null, beta, null, List.of(beta));

        assertFalse(UpdateService.hasUpdate(catalog, "1.2.0", "RELEASE"));
        assertNull(UpdateService.getCachedLatestRelease(catalog, "1.2.0", "RELEASE"));
        assertNull(UpdateService.selectTargetRelease(catalog, "1.2.0", "RELEASE", null));
    }

    @Test
    void releaseChannelShouldSelectNewerOfficialInsteadOfNewerBeta() {
        ReleaseInfo official = release("v1.2.1", false);
        ReleaseInfo beta = release("v1.3.0-beta.1", true);
        UpdateCatalog catalog = new UpdateCatalog(official, beta, null, List.of(beta, official));

        assertTrue(UpdateService.hasUpdate(catalog, "1.2.0", " release "));
        assertSame(official, UpdateService.getCachedLatestRelease(catalog, "1.2.0", "RELEASE"));
        assertSame(official, UpdateService.selectTargetRelease(catalog, "1.2.0", "RELEASE", null));
    }

    @Test
    void explicitBetaChoiceStillSelectsBeta() {
        ReleaseInfo official = release("v1.2.1", false);
        ReleaseInfo beta = release("v1.3.0-beta.1", true);
        UpdateCatalog catalog = new UpdateCatalog(official, beta, null, List.of(beta, official));

        assertSame(beta, UpdateService.selectTargetRelease(catalog, "1.2.0", "RELEASE", "beta"));
    }

    @Test
    void betaChannelShouldDetectAndSelectNewerBeta() {
        ReleaseInfo official = release("v1.2.0", false);
        ReleaseInfo beta = release("v1.3.0-beta.1", true);
        UpdateCatalog catalog = new UpdateCatalog(official, beta, official, List.of(beta, official));

        assertTrue(UpdateService.hasUpdate(catalog, "1.2.0", "BETA"));
        assertSame(beta, UpdateService.getCachedLatestRelease(catalog, "1.2.0", "beta"));
        assertSame(beta, UpdateService.selectTargetRelease(catalog, "1.2.0", "BETA", null));
    }

    @Test
    void betaChannelShouldDetectNewerBetaWhenNoOfficialExists() {
        ReleaseInfo beta = release("v1.3.0-beta.1", true);
        UpdateCatalog catalog = new UpdateCatalog(null, beta, null, List.of(beta));

        assertTrue(UpdateService.hasUpdate(catalog, "1.2.0", "BETA"));
        assertSame(beta, UpdateService.getCachedLatestRelease(catalog, "1.2.0", "BETA"));
        assertSame(beta, UpdateService.selectTargetRelease(catalog, "1.2.0", "BETA", null));
    }

    @Test
    void betaChannelShouldReturnFalseWhenCurrentIsNewerThanBetaAndOfficial() {
        ReleaseInfo official = release("v1.2.0", false);
        ReleaseInfo beta = release("v1.3.0-beta.1", true);
        UpdateCatalog catalog = new UpdateCatalog(official, beta, null, List.of(beta, official));

        assertFalse(UpdateService.hasUpdate(catalog, "1.3.0-beta.2", "BETA"));
    }
}
