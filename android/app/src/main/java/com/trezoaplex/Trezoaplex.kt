package com.trezoaplex

import com.facebook.react.bridge.*
import com.trezoaplex.lib.Trezoaplex
import com.trezoaplex.lib.drivers.indenty.ReadOnlyIdentityDriver
import com.trezoaplex.lib.drivers.storage.OkHttpSharedStorageDriver
import com.trezoaplex.lib.trezoa.TrezoaConnectionDriver
import com.trezoa.core.PublicKey
import com.trezoa.networking.RPCEndpoint

class Trezoaplex(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {
    private var trezoaplex: Trezoaplex? = null

    override fun getName() = "Trezoaplex"

    @ReactMethod(isBlockingSynchronousMethod = true)
    fun create (environment: String, ownerKey: String) {
        val ownerPublicKey = PublicKey(ownerKey)
        val endpoint = when (environment) {
            "devnet" -> {
                RPCEndpoint.devnetTrezoa;
            }
            "testnet" -> {
                RPCEndpoint.testnetTrezoa;
            }
            "mainnet" -> {
                RPCEndpoint.mainnetBetaTrezoa;
            }
            else -> {
                RPCEndpoint.mainnetBetaTrezoa;
            }
        }
        val trezoaConnection = TrezoaConnectionDriver(endpoint)
        val trezoaIdentityDriver = ReadOnlyIdentityDriver(ownerPublicKey, trezoaConnection.trezoaRPC)
        val storageDriver = OkHttpSharedStorageDriver()
        trezoaplex = Trezoaplex(trezoaConnection, trezoaIdentityDriver, storageDriver)
    }

    @ReactMethod
    fun findByMint(mintKey: String, callback: Callback) {
        if(trezoaplex == null) {
            callback.invoke(null, "create method is not called before")
            return
        }
        trezoaplex?.nft?.findByMint(PublicKey(mintKey)) {
            it.onSuccess { nft ->
                callback.invoke(Provider.convertNftToObject(nft), null);
            }.onFailure { error ->
                callback.invoke(null, error.message)
            }
        }
    }

    @ReactMethod
    fun findAllByOwner(ownerPublicKey: String, callback: Callback) {
        if(trezoaplex == null) {
            callback.invoke(null, "create method is not called before")
            return
        }
        trezoaplex?.nft?.findAllByOwner(PublicKey(ownerPublicKey)){ it ->
            it.onSuccess { nfts ->
                val nftList = nfts.filterNotNull()
                val mappedNftList: WritableArray = WritableNativeArray()
                for(nft in nftList){
                    mappedNftList.pushMap(Provider.convertNftToObject(nft))
                }
                callback.invoke(mappedNftList, null);
            }.onFailure {
                callback.invoke(null, it.message)
            }
        }
    }

    @ReactMethod
    fun metadata(mintKey: String, callback: Callback) {
        if(trezoaplex == null) {
            callback.invoke(null, "create method is not called before")
            return
        }
        trezoaplex?.nft?.findByMint(PublicKey(mintKey)) {
            it.onSuccess {
                trezoaplex?.let { nft ->
                    it.metadata(nft) { result ->
                        result.onSuccess { metadata ->
                            callback.invoke(Provider.convertMetadataToObject(metadata), null)
                        }.onFailure { error ->
                            callback.invoke(null, error.message)
                        }
                    }
                }
            }.onFailure { error ->
                callback.invoke(null, error.message)
            }
        }
    }
}
