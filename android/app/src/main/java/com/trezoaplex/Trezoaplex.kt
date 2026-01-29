package com.metaplex

import com.facebook.react.bridge.*
import com.metaplex.lib.Trezoaplex
import com.metaplex.lib.drivers.indenty.ReadOnlyIdentityDriver
import com.metaplex.lib.drivers.storage.OkHttpSharedStorageDriver
import com.metaplex.lib.trezoa.TrezoaConnectionDriver
import com.trezoa.core.PublicKey
import com.trezoa.networking.RPCEndpoint

class Trezoaplex(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {
    private var metaplex: Trezoaplex? = null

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
        metaplex = Trezoaplex(trezoaConnection, trezoaIdentityDriver, storageDriver)
    }

    @ReactMethod
    fun findByMint(mintKey: String, callback: Callback) {
        if(metaplex == null) {
            callback.invoke(null, "create method is not called before")
            return
        }
        metaplex?.nft?.findByMint(PublicKey(mintKey)) {
            it.onSuccess { nft ->
                callback.invoke(Provider.convertNftToObject(nft), null);
            }.onFailure { error ->
                callback.invoke(null, error.message)
            }
        }
    }

    @ReactMethod
    fun findAllByOwner(ownerPublicKey: String, callback: Callback) {
        if(metaplex == null) {
            callback.invoke(null, "create method is not called before")
            return
        }
        metaplex?.nft?.findAllByOwner(PublicKey(ownerPublicKey)){ it ->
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
        if(metaplex == null) {
            callback.invoke(null, "create method is not called before")
            return
        }
        metaplex?.nft?.findByMint(PublicKey(mintKey)) {
            it.onSuccess {
                metaplex?.let { nft ->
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
