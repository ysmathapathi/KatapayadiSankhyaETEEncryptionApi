// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract MessageAnchor {
  mapping(bytes32 => uint256) public timestamp;
  event Anchored(bytes32 indexed hash, uint256 when, address indexed sender);

  function anchor(bytes32 messageHash) external {
    require(messageHash != bytes32(0), "Invalid hash") ;
    require(timestamp[messageHash] == 0, "Hash already anchored");
    timestamp[messageHash] = block.timestamp;
    emit Anchored(messageHash, block.timestamp, msg.sender);
  }
}
