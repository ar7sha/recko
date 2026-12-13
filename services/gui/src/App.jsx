import { invoke } from "@tauri-apps/api/core";
import "./App.css";

function App() {
  return (
    <div>
      <h2 className="text-red-500">test</h2>
    </div>
  );
}
{
  /**
title-todo = make uds for gui <---> core
          -subs :
          -

comment :
GUI <---< Core (goal : the connection should be safe and secure) 
on linux and unix = >
layer one -> Unix Domain Sockets
layer two -> pre-shared secret(which is special for each installtion) prof with blake3 keyed mode  
layer three -> ECDH for making session encryption key
layer four -> chacha20-poly1305(with that key)
layer five -> real data + noice in json format
on windows = >
layer one -> WS with mTLS (certs are saved at Windows Certification Store)
layer two -> rea data in json format
comment : 
the activate file will decrypt all data with (argon2id(user pharse))
the deactivate file will encrypt all data with (argon2id(user pharse))

*/
}
export default App;
