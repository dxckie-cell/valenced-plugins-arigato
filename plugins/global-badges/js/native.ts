import { callNativeMethod, callNativeMethodSync } from '@valenced/modules/native'

/** `file://` URI of a still of the image's first frame, made natively and cached. Resolves to `ERR:` and why if it can't be made. */
export function stillOf(url: string) {
	return callNativeMethod('wolfie.global-badges.still', [url])
}

/** Synchronous, as it only looks on disk. Null if the still wasn't made before. */
export function cachedStillOf(url: string) {
	return callNativeMethodSync('wolfie.global-badges.cached', [url])
}

declare module '@valenced/modules/native' {
	interface NativeMethods {
		'wolfie.global-badges.cached': [[url: string], string | null]
		'wolfie.global-badges.still': [[url: string], string]
	}
}
